
package project.process;

import java.util.List;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;

import project.grpc.DataStorageServiceGrpc;
import project.grpc.ReadInputRequest;
import project.grpc.ReadInputResponse;
import project.grpc.WriteOutputRequest;
import project.grpc.WriteOutputResponse;

public class DataStorageClient implements DataStorageAPI, AutoCloseable {

    private final ManagedChannel channel;
    private final DataStorageServiceGrpc.DataStorageServiceBlockingStub stub;

    public DataStorageClient(String address) {
        channel = Grpc.newChannelBuilder(address, InsecureChannelCredentials.create()).build();
        stub = DataStorageServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public IntegerData readInput(InputSource source) {
        try {
            if (source == null || source.getIdentifier() == null) {
                return null;
            }
            if (source instanceof TypedInputSource typedSource) {
                return () -> typedSource.getValues();
            }
            ReadInputRequest request = ReadInputRequest.newBuilder()
                    .setInputPath(source.getIdentifier())
                    .build();
            ReadInputResponse response = stub.readInput(request);
            if (!response.getSuccess()) {
                System.err.println("Failed to read input: " + response.getErrorMessage());
                return null;
            }
            return new IntegerData() {
                @Override
                public List<Integer> getValues() {
                    return response.getValuesList();
                }
            };

        } catch (Exception e) {
            System.err.println("Failed to read input: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean writeOutput(OutputDestination destination, OutputData data) {

        try {
            if (destination == null || data == null) {
                return false;
            }
            WriteOutputRequest request = WriteOutputRequest.newBuilder()
                    .setOutputPath(destination.getPath())
                    .addAllValues(data.getValues())
                    .build();
            WriteOutputResponse response = stub.writeOutput(request);
            if (!response.getSuccess()) {
                System.err.println("Failed to write output: " + response.getErrorMessage());
                return false;
            }
            return true;

        } catch (Exception e) {
            System.err.println("Failed to write output: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void close() {
        channel.shutdown();
    }
}
