Please note, important security technologies such as password hashing,
authentication hardening, input sanitization, and other best practices are not fully implemented as this project was just made to pass an assigment.
INSTALLATION & SETUP INSTRUCTIONS

application login details
username: john
password: john

and 

username : peter
password : peter

Import the Database

Locate the SQL file included in the project.

Open phpMyAdmin or your MySQL manager.

Create a new database using the same name as the SQL file. Example: if the file is "project.sql", the database name should also be "project".

Import the SQL file into the newly created database.

Configure Database Credentials

Open the backend folder.

Locate the configuration file that contains the database connection settings (for example: config.php or .env).

Update the following values to match your system:

DB_HOST = localhost
DB_USER = your_mysql_username
DB_PASS = your_mysql_password
DB_NAME = your_database_name (must match the SQL file name)

Ensure PHP and MySQL Are Installed

Make sure PHP 8 or higher is installed.

Ensure MySQL or MariaDB server is installed.

Confirm PHP extensions are enabled:

mysqli

pdo_mysql

Configure PHP to Work With MySQL

Open your php.ini file.

Make sure the following lines are enabled (remove the semicolon at the start if it exists):

extension=mysqli
extension=pdo_mysql

Restart Apache or your server after editing php.ini.

Serve the Backend Folder
Place the backend folder inside your server’s root directory.

Examples:

XAMPP (Windows): C:\xampp\htdocs\backend

WAMP: C:\wamp64\www\backend

Linux Apache: /var/www/html/backend

Access it in your browser using:
http://localhost/backend/

Start the Server

If using XAMPP, WAMP, or MAMP, start Apache and MySQL.

If using PHP’s built-in server, you can also run:
php -S localhost:8000 -t backend

Additional Notes

Ensure proper file permissions for backend files.

If the project contains an ".env.example" file, rename it to ".env".

Restart Apache after any configuration changes.

after everything is set up, 