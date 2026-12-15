package project.network;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.protobuf.services.ProtoReflectionService;
import project.conceptual.Computation;
import project.conceptual.ComputationAPI;
import project.grpc.ComputeGrpcService;
import project.process.DataStorageClient;

public class ComputeGrpcServer {
	
	
	public static void main(String[] args) throws Exception {
		int port = 50051;
		DataStorageClient dataStorage = new DataStorageClient("localhost:50052");
		ComputationAPI computation = new Computation();
		MultiThreadedComputeEngine engine = new MultiThreadedComputeEngine(dataStorage, computation);
		Server server = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
				.addService(new ComputeGrpcService(engine))
				.addService(ProtoReflectionService.newInstance())
				.build()
				.start();
		System.out.println("gRPC server running on port " + port);
		Runtime.getRuntime().addShutdownHook(
	            new Thread(() -> {
	                server.shutdown();
	                engine.close();
	                dataStorage.close();
	            })
	        );
		server.awaitTermination();
	}
}
