========================================================
  LIBRARY MANAGEMENT SYSTEM
  CSY2094 Practical Skills Assessment #2
  Student: Sidhant Chaurasiya
========================================================

DESCRIPTION
-----------
A Java Swing desktop application for managing library
books, members, and loans using file-based persistence.

HOW TO COMPILE
--------------
Open a terminal in the LibraryManagementSystem folder and run:

  javac -d out -sourcepath src src/com/library/gui/MainFrame.java

Or open the project in IntelliJ IDEA and build from the IDE.

HOW TO RUN
----------
After compiling:

  java -cp out com.library.gui.MainFrame

Or run directly from IntelliJ IDEA using the Run button.

DATA FILES
----------
Books  -> data/books.txt
Members-> data/members.txt
Loans  -> data/loans.txt

File Format (CSV):
  books.txt   : bookId,title,author,category,isbn,available
  members.txt : memberId,name,email,phone
  loans.txt   : loanId,bookId,memberId,issueDate,returnDate,status

FEATURES
--------
- Add, Update, Delete, Search books
- Register, Update, Delete, Search members
- Issue books to members
- Return books
- Generate statistics report
- Full input validation
- Custom exception handling
- Data persists between sessions

OOP CONCEPTS DEMONSTRATED
--------------------------
- Abstraction   : LibraryItem (abstract), User (abstract)
- Inheritance   : Book extends LibraryItem, Member extends User
- Encapsulation : Private fields with getters/setters in all classes
- Polymorphism  : getDisplayInfo() overridden in Book, getUserInfo() in Member

ARCHITECTURE
------------
Presentation  -> gui/ (MainFrame, BookPanel, MemberPanel, LoanPanel, ReportPanel)
Service       -> service/ (BookService, MemberService, LoanService)
Data Access   -> storage/ (FileManager)
Model         -> model/ (LibraryItem, Book, User, Member, Loan)
Utility       -> util/ (ValidationUtil)
Exceptions    -> exception/ (InvalidInputException, DuplicateRecordException,
                              BookNotAvailableException, RecordNotFoundException)
