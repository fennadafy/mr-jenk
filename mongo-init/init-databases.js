const services = [
  {
    db: "user_db",
    user: process.env.USER_DB_USER,
    pass: process.env.USER_DB_PASSWORD
  },
  {
    db: "product_db",
    user: process.env.PRODUCT_DB_USER,
    pass: process.env.PRODUCT_DB_PASSWORD
  },
  {
    db: "media_db",
    user: process.env.MEDIA_DB_USER,
    pass: process.env.MEDIA_DB_PASSWORD
  },
];

services.forEach(({ db: dbName, user, pass }) => {
   if (!user || !pass) throw new Error("Missing credentials for " + dbName);
  const database = db.getSiblingDB(dbName);
  database.createUser({
    user: user,
    pwd: pass,
    roles: [{ role: "readWrite", db: dbName }],
  });
  database.createCollection("_init");
});