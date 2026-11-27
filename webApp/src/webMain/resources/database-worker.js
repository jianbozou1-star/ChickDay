/* SQLDelight Worker：SQL.js 执行 SQLite，IndexedDB 保存数据库文件。 */
const databaseName = new URLSearchParams(self.location.search).get('database');
const storeName = 'sqlite-files';
const fileKey = 'database';
const storageVersion = 1;
let sqlDatabase;
let sqlite;
let storage;
let storageRevision = 0;
let transactionOpen = false;

const openStorage = () => new Promise((resolve, reject) => {
  const request = indexedDB.open(databaseName, storageVersion);
  request.onupgradeneeded = () => request.result.createObjectStore(storeName);
  request.onsuccess = () => resolve(request.result);
  request.onerror = () => reject(request.error);
  request.onblocked = () => reject(new Error('Database storage is blocked'));
});

const readFile = () => new Promise((resolve, reject) => {
  const transaction = storage.transaction(storeName, 'readonly');
  const request = transaction.objectStore(storeName).get(fileKey);
  request.onsuccess = () => resolve(request.result);
  transaction.onerror = () => reject(transaction.error);
  transaction.onabort = () => reject(transaction.error);
});

const saveFile = () => new Promise((resolve, reject) => {
  const bytes = sqlDatabase.export();
  const transaction = storage.transaction(storeName, 'readwrite');
  const store = transaction.objectStore(storeName);
  const request = store.get(fileKey);
  request.onsuccess = () => {
    // 同一浏览器多个页面写入时，拒绝用旧快照覆盖其他页面的数据。
    if ((request.result?.revision || 0) !== storageRevision) {
      transaction.abort();
      return;
    }
    store.put({ bytes, revision: storageRevision + 1 }, fileKey);
  };
  transaction.oncomplete = () => {
    storageRevision += 1;
    resolve();
  };
  transaction.onerror = () => reject(transaction.error);
  transaction.onabort = () => reject(transaction.error);
});

const restoreDatabase = async (force = false) => {
  const snapshot = await readFile();
  const revision = snapshot?.revision || 0;
  if (force || !sqlDatabase || revision !== storageRevision) {
    if (sqlDatabase) sqlDatabase.close();
    sqlDatabase = snapshot ? new sqlite.Database(snapshot.bytes) : new sqlite.Database();
    storageRevision = revision;
  }
};

const initialize = async () => {
  if (!databaseName) throw new Error('Missing database name');
  importScripts('sqlite/sql-wasm.js');
  sqlite = await initSqlJs({ locateFile: (file) => `sqlite/${file}` });
  storage = await openStorage();
  await restoreDatabase();
};

// 串行处理消息，避免异步落盘与下一条 SQL 交错。
const ready = initialize();
ready.catch(() => {});
let queue = Promise.resolve();
self.onmessage = ({ data }) => {
  queue = queue.then(async () => {
    const { id, action, sql, params } = data;
    try {
      await ready;
      if (!transactionOpen) await restoreDatabase();
      let results = { values: [] };
      let rowCount = 0;
      if (action === 'exec') {
        if (!sql) throw new Error('Missing SQL statement');
        results = sqlDatabase.exec(sql, params || [])[0] || results;
        rowCount = sqlDatabase.getRowsModified();
        const command = sql.trim().split(/\s+/, 1)[0].toUpperCase();
        if (command === 'BEGIN') {
          transactionOpen = true;
        } else if (command === 'COMMIT' || command === 'END' || command === 'ROLLBACK') {
          transactionOpen = false;
          await saveFile();
        } else if (!transactionOpen && command !== 'SELECT' && command !== 'EXPLAIN') {
          await saveFile();
        }
      } else if (action === 'begin_transaction') {
        sqlDatabase.run('BEGIN TRANSACTION');
        transactionOpen = true;
      } else if (action === 'end_transaction' || action === 'rollback_transaction') {
        sqlDatabase.run(action === 'end_transaction' ? 'COMMIT' : 'ROLLBACK');
        transactionOpen = false;
        await saveFile();
      } else {
        throw new Error(`Unsupported database action: ${action}`);
      }
      self.postMessage({ id, results, rowCount });
    } catch (error) {
      // 写入落盘失败时，恢复持久化快照，避免后续读取误显示未保存的数据。
      if (storage && !transactionOpen) {
        try {
          await restoreDatabase(true);
        } catch (_) {
          // 保留首次失败信息，由页面提供重试。
        }
      }
      self.postMessage({ id, error: { message: error?.message || String(error) } });
    }
  });
};
