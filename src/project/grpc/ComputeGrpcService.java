package project.grpc;

import io.grpc.stub.StreamObserver;

import project.network.ComputeEngineAPI;
import project.network.JobRequest;
import project.network.ResultDelimiters;

import project.process.InputSource;
import project.process.OutputDestination;
import project.process.TypedInputSource;

public class ComputeGrpcService extends ComputeServiceGrpc.ComputeServiceImplBase {

    private final ComputeEngineAPI computeEngine;

    public ComputeGrpcService(ComputeEngineAPI computeEngine) {
        this.computeEngine = computeEngine;
    }

    @Override
    public void submitJob(ComputeJobRequest request, StreamObserver<ComputeJobResponse> responseObserver) {

        System.out.println("Received gRPC request:");
        System.out.println("Input: " + request.getInputPath());
        System.out.println("Numbers: " + request.getInputNumbersList());
        System.out.println("Output: " + request.getOutputPath());

        ComputeJobResponse.Builder response = ComputeJobResponse.newBuilder();

        try {
            boolean hasFile = request.hasInputPath() && !request.getInputPath().isBlank();
            boolean hasNumbers =request.getInputNumbersCount() > 0;
            if (!hasFile && !hasNumbers){
                throw new IllegalArgumentException("Input is required");
            }
            if (hasFile && hasNumbers){
                throw new IllegalArgumentException("Only one input source can be provided");
            }
            if (!request.hasOutputPath() || request.getOutputPath().isBlank()){
                throw new IllegalArgumentException("Output path is required");
            }
            InputSource inputSource;
            if (hasNumbers) {
                inputSource = new TypedInputSource(request.getInputNumbersList());
            }else{
                inputSource = () -> request.getInputPath();
            }

            OutputDestination outputDestination = () -> request.getOutputPath();

            ResultDelimiters defaults = ResultDelimiters.defaults();

            ResultDelimiters delimiters = new ResultDelimiters() {

                @Override
                public String getInputResultDelimiter() {

                    if (request.hasInputResultDelimiter() && !request.getInputResultDelimiter().isEmpty()) {
                        return request.getInputResultDelimiter();
                    }
                    return defaults.getInputResultDelimiter();
                }

                @Override
                public String getResultDelimiter() {
                    if (request.hasResultDelimiter() && !request.getResultDelimiter().isEmpty()) {
                        return request.getResultDelimiter();
                    }

                    return defaults.getResultDelimiter();
                }
            };

            JobRequest job = new JobRequest() {

                @Override
                public InputSource getInputSource() {
                    return inputSource;
                }

                @Override
                public OutputDestination getOutputDestination() {
                    return outputDestination;
                }

                @Override
                public ResultDelimiters getDelimiters() {
                    return delimiters;
                }
            };

            boolean success = computeEngine.submitJob(job);

            response.setSuccess(success);

            if (!success) {
                response.setErrorMessage("Computation failed");
            }

        } catch (Exception e) {
            response.setSuccess(false).setErrorMessage("Computation failed: " + e.getMessage());
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}