# Expense tracker

Java Swing desktop app to record income and expenses, made with a classmate for an advanced Java class. The interface is in French.

- register and log in
- add income and expenses by category (food, transport, rent, health, leisure, other)
- charts and totals
- export to PDF

Users are stored in a SQLite database and operations in a CSV file, both created in your home folder the first time you run it.

## Run it

It's a NetBeans project, Java 21. These jars have to be added to the project libraries, the paths in `nbproject/project.properties` point to my own machine:

- sqlite-jdbc 3.51.1.0
- jfreechart 1.5.6
- pdfbox, pdfbox-io and fontbox 3.0.6
- commons-logging 1.3.5

Then run `gestiondepenses.Main`.

Passwords are saved as plain text in the local database, so don't use a real one.
