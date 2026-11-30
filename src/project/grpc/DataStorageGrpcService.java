
package project.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import project.process.DataStorageAPI;
import project.process.InputSource;
import project.process.IntegerData;
import project.process.OutputDestination;
import project.process.OutputData;

public class DataStorageGrpcService extends DataStorageServiceGrpc.DataStorageServiceImplBase {

    private final DataStorageAPI dataStorage;

    public DataStorageGrpcService(DataStorageAPI dataStorage) {
        this.dataStorage = dataStorage;
    }

    @Override
    public void readInput(ReadInputRequest request, StreamObserver<ReadInputResponse> responseObserver) {
        try {
            InputSource source = () -> request.getInputPath();

            IntegerData data = dataStorage.readInput(source);

            if (data == null || data.getValues() == null) {
                responseObserver.onError(Status.NOT_FOUND
                                .withDescription("Unable to read input file")
                                .asRuntimeException()
                );
                return;
            }

            ReadInputResponse response = ReadInputResponse.newBuilder()
                    .addAllValues(data.getValues())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Data storage read failed")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void writeOutput(
            WriteOutputRequest request,
            StreamObserver<WriteOutputResponse> responseObserver) {

        try {
            OutputDestination destination = () -> request.getOutputPath();
            OutputData output = () -> request.getValuesList();
            boolean success = dataStorage.writeOutput(destination, output);
            WriteOutputResponse response = WriteOutputResponse.newBuilder()
                            .setSuccess(success)
                            .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                            .withDescription("Data storage write failed")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}
