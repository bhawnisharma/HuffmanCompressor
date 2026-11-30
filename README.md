# HuffmanCompressor
Huffman Coding Text Compressor (Java, Servlets, JDBC, MySQL, React)

## Setup
1. Open MySQL Workbench and run `sql/schema.sql`.
   If `huffman_db` already exists, run `sql/upgrade.sql` instead.
2. Copy `src/db.properties.example` to `src/db.properties` and to `webapp/WEB-INF/classes/db.properties`, then write your MySQL password in both.
3. Compile from the project folder:

```
javac -cp "lib/*" -d webapp/WEB-INF/classes (Get-ChildItem -Recurse src -Filter *.java).FullName
```

4. Copy the `webapp` folder to `C:\tomcat\webapps\huffman` and start Tomcat.
5. Open http://localhost:8080/huffman/

The pages use React from a CDN, so the browser needs internet.
