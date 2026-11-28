# タスク管理システム

商品企画部向けのタスク管理 Web アプリです。Java 17、Tomcat 10.1、Servlet 6.0、JSP・JSTL、JDBC、MySQL 8.4 を使用します。成果物は `target/task-management.war` です。

## Eclipse

1. **File > Import > Maven > Existing Maven Projects** で、このディレクトリの `pom.xml` を取り込みます。
2. **Window > Preferences > Java > Installed JREs** に JDK 17 を登録し、必要に応じて **Execution Environments > JavaSE-17** に割り当てます。
3. 共有設定 **Run > Run Configurations > Maven Build > Task Management - package** を実行します。手動で設定する場合は Maven ビルドの Goals に `package`、JRE に JDK 17 を指定して実行します。PowerShell からも ` .\mvnw.cmd package` でビルドできます。

## MySQL と Tomcat への配備

1. MySQL 管理ユーザで `db/schema.sql`、`db/seed.sql` の順に実行します。文字コードは UTF-8（mysql CLI では `--default-character-set=utf8mb4`）です。
2. DB にアプリ用ユーザを用意します。権限は `m_user`・`m_category`・`m_status` の SELECT、`t_task` の SELECT・INSERT・UPDATE・DELETE、`t_comment` の SELECT・INSERT・DELETE です。
3. MySQL Connector/J 9.7.0 の JAR を Tomcat の `lib` に配置します。Maven で一度ビルドするとローカル Maven リポジトリの `com/mysql/mysql-connector-j/9.7.0` 配下に保存されます。
4. `config/task-management.xml.example` を Tomcat の `conf/Catalina/localhost/task-management.xml` にコピーし、JDBC URL・ユーザ名・パスワードを設定します。実際の資格情報は Tomcat 側に保管します。
5. `target/task-management.war` を Tomcat の `webapps` に配置し、Tomcat を起動します。標準の HTTP ポートでは `http://localhost:8080/task-management/` が入口です。

### 初期ユーザ

実行中の MySQL に、`m_user` の INSERT 権限を持つ DB ユーザで作成します。下記は Windows PowerShell の例です。DB と新規ユーザのパスワードはコンソールに非表示で入力します。

```powershell
$driver = Join-Path $env:USERPROFILE '.m2/repository/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar'
java -cp "target/classes;$driver" task.tools.CreateUser 'jdbc:mysql://127.0.0.1:3306/task_db?sslMode=REQUIRED' db_admin employee1 '社員１'
```

パスワードは承認済みの PBKDF2 形式で保存します。要件の `m_user.password VARCHAR(32)` とその他のテーブル・列定義を使用します。

## ソースの場所

- `src/main/java/task/web` に Servlet と共通 Filter
- `src/main/java/task/service` に入力検証、操作権限、トランザクション
- `src/main/java/task/dao` に JDBC の SQL
- `src/main/webapp/WEB-INF/jsp` に画面テンプレート

追加仕様に合わせ、期限がないタスクは一覧で空欄にします。タスクの編集・削除は現在の担当者、コメントの個別削除は投稿者が行えます。タスク削除時は関連コメントも同じトランザクションで削除します。
