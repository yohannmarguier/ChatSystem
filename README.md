# Chatsystem

This project implements a distributed chat system between multiple users on the same local network.  
The goal is to implement a Java application that allows:
- automatic discovery of contacts on the network,
- message exchange between users,
- an architecture without any central component.

The project is carried out as part of the **Advanced Programming in Java – INSA 4IR** module.

## Prerequisites

- **Java** 25
- **Maven** 3.x
- Access to a local network allowing communication between several machines.

## Compilation

From the root of the repository:

```bash
mvn compile
mvn dependency:copy-dependencies
```

## Execution
The entry point of the application is the `fr.insa.chatsystem.App` class.
The program takes one command-line parameter: a user identifier (`nId_user`) (an integer) used to distinguish different users on the network.

### Windows:
```bash
java -cp "target/classes;target/dependency/*" fr.insa.chatsystem.App <nId_user>
```
### OSX/Linux:
```bash
java -cp "target/classes:target/dependency/*" fr.insa.chatsystem.App <nId_user>
```

Replace `<nId_user>` with an integer (e.g. 1, 2, etc.).

## Commands in the program

- Quit the network `quit`
- Change pseudo `np <new_pseudo>`
- Print ContactList `ls`

## Testing

  ```bash
  mvn test
  ```

## Authors
  - Marguier Yohann
  - Inkaya Efe
  - Morra-Fischer Mathis