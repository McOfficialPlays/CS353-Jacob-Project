package project.process;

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

        channel = Grpc.newChannelBuilder(
                address,
                InsecureChannelCredentials.create()
        ).build();

        stub = DataStorageServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public IntegerData readInput(InputSource source) {

        ReadInputRequest request = ReadInputRequest.newBuilder()
                .setInputPath(source.getIdentifier())
                .build();

        ReadInputResponse response = stub.readInput(request);

        // Convert response.getValuesList() into IntegerData
        // using your existing IntegerData implementation.
        return null; // Replace with conversion
    }

    @Override
    public boolean writeOutput(
            OutputDestination destination,
            OutputData data) {

        WriteOutputRequest request = WriteOutputRequest.newBuilder()
                .setOutputPath(destination.getPath())
                .addAllValues(data.getValues())
                .build();

        WriteOutputResponse response = stub.writeOutput(request);

        return response.getSuccess();
    }

    @Override
    public void close() {
        channel.shutdown();
    }
}