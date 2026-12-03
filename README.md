# Student Table GUI (Java Swing)

A small Java Swing application that shows students in a table and supports
simple maintenance, queries and file loading/saving.

## Features

- **File**: load `students.txt`, save the current table as `students_copy.txt`
- **Maintenance**: add a new student, delete the selected student
- **Query**: find the highest GPA, calculate the average GPA, count students
  with a GPA greater than or equal to a given grade
- **Help**: about dialog

## Data format

`students.txt` is comma-separated; the first line holds the column headers:

```
ID, NAME SURNAME, AGE, GPA
101,John Doe,20,3.7
```

## Run

Run from the project folder, so that `students.txt` can be found:

```
javac -d out src/studenttable/*.java
java -cp out studenttable.StudentTable
```

With the sample data, the highest GPA is 3.9 and the average GPA is 3.54.
