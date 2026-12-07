# Prime Factor Finder

## Project Overview

This system performs prime factorization. For each positive integer, the system finds all of its prime factors. Repeated factors are included when a prime divides the input more than once.

For example:

- Input: 84
- Output: 2, 2, 3, 7

Another example:

- Input: 100
- Output: 2, 2, 5, 5

Prime factorization was selected because larger integers require substantially more computation than simple arithmetic operations. The system supports multithreaded computation, allowing multiple integers to be processed concurrently.

## System Architecture

The system is divided into three separate processes that communicate using gRPC and Protocol Buffers.

### Compute Client

The compute client provides a command-line interface that allows the user to:

- Select an existing input file.
- Manually enter a list of integers.
- Specify an output file.
- Optionally specify custom output delimiters.
- Submit a computation job to the compute server.

### Compute Server

The compute server receives computation requests from the client and coordinates the computation and data storage components.

The `MultiThreadedComputeEngine` processes multiple integers concurrently using a thread pool. The compute engine communicates with the data storage server through `DataStorageClient`, which implements the existing `DataStorageAPI` interface.

### Data Storage Server

The data storage server runs as a separate process and is responsible for reading input files and writing computation results to output files.

The compute server communicates with the data storage server using gRPC and Protocol Buffers. Since `DataStorageClient` implements `DataStorageAPI`, the existing compute engine does not need to be modified to support remote data storage.

## System Design

![System Design Diagram](images/SysDiagram.png)

The distributed system follows this communication structure:

```text
ComputeClient
      |
      | gRPC / Port 50051
      |
ComputeGrpcServer
      |
MultiThreadedComputeEngine
      |
DataStorageClient
      |
      | gRPC / Port 50052
      |
DataStorageGrpcServer
      |
DataStorage
      |
File System
```

## Protocol Buffers

The system uses two Protocol Buffer definition files:

| File | Purpose |
|---|---|
| `compute.proto` | Communication between the compute client and compute server |
| `datastorage.proto` | Communication between the compute server and data storage server |

The data storage service supports two remote operations:

- `ReadInput`: Reads integers from an input file and returns them to the compute server.
- `WriteOutput`: Receives formatted computation results and writes them to an output file.

## Building the Project

The project uses Gradle for dependency management, Protocol Buffer generation, compilation, and testing.

To build the project on Windows:

```powershell
.\gradlew.bat clean build
```

To manually generate the Protocol Buffer and gRPC classes:

```powershell
.\gradlew.bat generateProto
```

## Running the System

The three Java applications must be started in the following order:

| Order | Java Class | Port |
|---|---|---|
| 1 | `project.process.DataStorageGrpcServer` | 50052 |
| 2 | `project.network.ComputeGrpcServer` | 50051 |
| 3 | `project.network.ComputeClient` | N/A |

Each application should be launched as a separate Java process. Both servers must remain running while the client submits computation requests.

The current implementation assumes that all processes run locally and have access to the same filesystem.

## Example Computation

The user can manually enter the following integers:

```text
25, 30, 84, 100
```

Using the default delimiters, the expected output file contains:

```text
[25:5;5, 30:2;3;5, 84:2;2;3;7, 100:2;2;5;5]
```

The default input/result delimiter is `:` and the default prime factor delimiter is `;`. These delimiters can be customized through the compute client.

## Testing

The system uses JUnit and Mockito for automated testing.

The compute engine integration tests continue to use `InMemoryDataStore`, which implements the same `DataStorageAPI` interface as the production data storage client.

This allows the compute engine to be tested independently without requiring a running data storage server or network connection.

To run the automated tests:

```powershell
.\gradlew.bat test
```

## Checkpoint 7

The following changes were implemented for Checkpoint 7:

- Moved the data storage component into a separate process.
- Created a Protocol Buffer definition for the data storage API.
- Implemented a gRPC data storage server.
- Implemented a gRPC data storage client that implements `DataStorageAPI`.
- Updated the compute server to communicate with the remote data storage server.
- Preserved the existing compute engine and process API interfaces.
- Continued using an in-memory data store for JUnit integration testing.

