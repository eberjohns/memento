# Room in plain words

- **Entity**: a Kotlin class that is one table row (`NoteEntity`).
- **DAO**: an interface listing the queries you need (`getAllNotes()`, `insert(note)`).
- **Database**: ties entities and DAOs together; has a **version number**.
- **Repository**: our own class that sits in front of the DAO and adds our rules (bump `rev`, set timestamps, write relations). The UI only ever talks to repositories.
- **Migration**: instructions for turning the old database shape into the new one without losing data. Ours always back up first.
- **Flow**: a DAO can return a stream of results that updates the screen automatically when data changes.
