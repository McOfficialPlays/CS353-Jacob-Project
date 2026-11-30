package project.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import project.network.ComputeEngineAPI;
import project.network.JobRequest;
import project.network.ResultDelimiters;
import project.process.InputSource;
import project.process.OutputDestination;

public class ComputeGrpcService extends ComputeServiceGrpc.ComputeServiceImplBase{
	private final ComputeEngineAPI computeEngine;
	
	public ComputeGrpcService(ComputeEngineAPI computeEngine) {
		this.computeEngine = computeEngine;
	}
	
	@Override
	public void submitJob(ComputeJobRequest request, StreamObserver<ComputeJobResponse> responseObserver) {
		System.out.println("Received gRPC request:");
        System.out.println("Input: " + request.getInputPath());
        System.out.println("Output: " + request.getOutputPath()); 
		try {
	            if (request.getInputPath().isEmpty() || request.getOutputPath().isEmpty()) {
	            		responseObserver.onError(
	            				Status.INVALID_ARGUMENT
	            				.withDescription("Input and output paths are required")
	            				.asRuntimeException()
	            		);
	            		return;
	            }
	            InputSource inputSource = () -> request.getInputPath();
	            OutputDestination outputDestination = () -> request.getOutputPath();
	            ResultDelimiters delimiters;
	            //allow defaults 
	            if (request.getInputResultDelimiter().isEmpty() && request.getResultDelimiter().isEmpty()) {
	                delimiters = ResultDelimiters.defaults();
	            } else {
	            	
		            delimiters = new ResultDelimiters() {
		            	
						@Override
						public String getInputResultDelimiter() {
							// TODO Auto-generated method stub
							  return request.getInputResultDelimiter();
						}
	
						@Override
						public String getResultDelimiter() {
							// TODO Auto-generated method stub
							return request.getResultDelimiter();
						}
		            };
	            }
	            JobRequest job = new JobRequest() {
	                

	    			@Override
	    			public InputSource getInputSource() {
	    				// TODO Auto-generated method stub
	    				return inputSource;
	    			}

	    			@Override
	    			public OutputDestination getOutputDestination() {
	    				// TODO Auto-generated method stub
	    				return outputDestination;
	    			}

	    			@Override
	    			public ResultDelimiters getDelimiters() {
	    				// TODO Auto-generated method stub
	    				return delimiters;
	    			}
	    		};
	    		boolean success = computeEngine.submitJob(job);
	    		ComputeJobResponse response = ComputeJobResponse.newBuilder()
	    				.setSuccess(success)
	    				.setErrorMessage(success ? "" : "Computation failed")
	    				.build();
	    		responseObserver.onNext(response);
	    		responseObserver.onCompleted();
	          }catch(Exception e) {
	        	  responseObserver.onError(Status.INTERNAL
	        			  .withDescription("Server computation error")
	        			  .withCause(e)
	        			  .asRuntimeException()
	        	  );
	          }	            	
	}
	
}