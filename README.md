# YOU MATTER

**A digital platform for mental well-being and personal safety.**

YOU MATTER is a Java web application where users can record how they feel, join community groups and activities, and plan safer journeys with trusted contacts. It was built as a college Project Based Learning (PBL) project.

## Features

- **Accounts:** registration, login and logout, with passwords hashed using BCrypt
- **Well-being:** mood check-ins with optional notes, recent mood history and self-care tips
- **Connection:** community groups and activity registration
- **Safety:** trusted contacts, journeys, safety check-ins and arrival confirmation
- **Women's safety:** helpline links and optional location sharing
- **QR:** a code to open the app on a phone, and a camera-based QR scanner

## Technologies

| Layer | Used |
|---|---|
| Frontend | JSP, HTML, CSS, JavaScript |
| Backend | Java 17, Jakarta Servlet 6 |
| Server | Apache Tomcat 10.1 |
| Database | H2 (default), MariaDB or MySQL (optional) |
| Build | Maven (WAR) |
| Libraries | jBCrypt, html5-qrcode, qrcode-generator |

## Project structure

```
you-matter/
├── database/schema.sql          Tables and sample data
├── src/main/java/com/youmatter/
│   ├── config/                  Database connection
│   ├── dao/                     Database queries
│   ├── service/                 Login and registration logic
│   ├── web/                     Servlet (request handling)
│   └── model/                   Placeholder for model classes
├── src/main/webapp/
│   ├── index.jsp                Landing, sign in and register
│   ├── WEB-INF/views/           Application pages
│   └── assets/                  CSS and JavaScript
├── pom.xml                      Maven build file
└── START.bat                    Windows launcher for the ready-to-run download
```

## Run it (Windows, easiest)

1. Install Java 17 or newer from [adoptium.net](https://adoptium.net).
2. Download the ready-to-run ZIP from this repository's **Releases** page and extract it.
3. Double-click `START.bat` and keep the window open.
4. Open http://localhost:8080/you-matter/ and create an account.

`START.bat` needs the `tomcat` folder, which is included in the Releases ZIP and not in the source code.

## Build from source

With Java 17+, Maven and Tomcat 10.1 installed:

```
mvn clean package
```

Copy `target/you-matter.war` into Tomcat's `webapps` folder and start Tomcat. An H2 database is created automatically.

## Using MariaDB or MySQL

Set `YM_DB_URL`, `YM_DB_USER` and `YM_DB_PASSWORD` as environment variables before starting. Create the database first; the tables are created automatically. Never commit real credentials.

The Maven build includes the MySQL driver only. The ready-to-run ZIP includes the MariaDB driver only.

## Screenshots

_To be added._

## Testing status

Compiled from source and tested with HTTP requests on Linux, using H2: registration, login, logout, protected pages, mood check-in, joining a group, registering for an activity, adding and removing a contact, starting a journey, check-in and arrival.

Not yet verified: the Maven build, browser interaction, camera scanning, location sharing, phone access and `START.bat` on Windows.

## Limitations

- No emergency alerts are sent. Calls and location sharing are started by the user.
- This is a student project, not a substitute for professional care or emergency services.
- No password reset.
- The sample activities are dated January 2027 and disappear from the list once past.

## Third-party libraries

The bundled [html5-qrcode](https://github.com/mebjas/html5-qrcode) and [qrcode-generator](https://github.com/kazuhikoarase/qrcode-generator) files belong to their authors and keep their own licenses.
