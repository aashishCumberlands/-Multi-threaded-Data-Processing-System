# Data Processing System — Java & Go

A multi-threaded Data Processing System that simulates worker threads processing data in parallel. Implemented in **Java** and **Go** to compare concurrency models, synchronization techniques, and error-handling strategies.

## Author

Aashish Sapkota

## Project Structure

```
DataProcessingSystem/
├── README.md
├── java/
│   └── src/
│       ├── DataProcessingSystem.java   # Main entry point (ExecutorService)
│       ├── SharedQueue.java            # Thread-safe queue (ReentrantLock)
│       ├── SharedResults.java          # Synchronized results storage
│       ├── Task.java                   # Task model
│       └── Worker.java                 # Worker thread (Runnable)
├── go/
│   ├── go.mod                          # Go module definition
│   └── main.go                         # Full implementation (goroutines + channels)
├── screenshots/
│   ├── Go1Running.png                  # Go program output (part 1)
│   ├── Go2Running.png                  # Go program output (part 2)
│   ├── Java1Running.png                # Java program output (part 1)
│   ├── Java2Running.png                # Java program output (part 2)
│   └── Java3Running.png                # Java program output (part 3)
└── report/
    └── Report.docx                     # APA 7 formatted report
```

## How to Run

### Java

```bash
cd java/src
javac *.java
java DataProcessingSystem
```

### Go

```bash
cd go
go run main.go
```

## Features

- **Shared Queue** with synchronized `addTask()` / `getTask()` methods
- **Worker Threads** that process tasks concurrently and write to shared results
- **Concurrency Management**: ReentrantLock (Java) and Channels + WaitGroup (Go)
- **Exception/Error Handling**: try-catch (Java) and error returns with defer (Go)
- **Logging**: File-based logging for all worker activity and errors
- **Results Output**: Results saved to `results_output.txt`
