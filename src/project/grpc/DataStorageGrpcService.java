
package project.grpc;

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
    	ReadInputResponse.Builder response = ReadInputResponse.newBuilder();
        try {
        	if (!request.hasInputPath() || request.getInputPath().isBlank()) {
                throw new IllegalArgumentException("Input path is required");
            }
            InputSource source = () -> request.getInputPath();

            IntegerData data = dataStorage.readInput(source);
           
            if (data == null || data.getValues() == null) {
            	response.setSuccess(false).setErrorMessage("Unable to read input file");
                return;
            }else{
            	response.addAllValues(data.getValues()).setSuccess(true);
            }
        } catch (Exception e) {
        	response.setSuccess(false).setErrorMessage("Data storage read failed: " + e.getMessage());
        }
        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }

    @Override
    public void writeOutput(WriteOutputRequest request,StreamObserver<WriteOutputResponse> responseObserver) {
    	WriteOutputResponse.Builder response = WriteOutputResponse.newBuilder();
        try {
        	 if (!request.hasOutputPath() || request.getOutputPath().isBlank()) {
                 throw new IllegalArgumentException("Output path is required");
             }
            OutputDestination destination = () -> request.getOutputPath();
            OutputData output = () -> request.getValuesList();
            boolean success = dataStorage.writeOutput(destination, output);
            response.setSuccess(success);
            if (!success) {
                response.setErrorMessage("Unable to write output file");
            }
        } catch (Exception e) {
        	response.setSuccess(false).setErrorMessage("Data storage write failed: " + e.getMessage());
        }
        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}