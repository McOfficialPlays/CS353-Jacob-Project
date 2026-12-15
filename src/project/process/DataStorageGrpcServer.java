package project.process;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.protobuf.services.ProtoReflectionService;
import project.grpc.DataStorageGrpcService;

public class DataStorageGrpcServer {
	
	
	public static void main(String[] args) throws Exception {
		int port = 50052;
		DataStorageAPI storage = new DataStorage();
		Server server = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
				.addService(new DataStorageGrpcService(storage))
				.addService(ProtoReflectionService.newInstance())
				.build()
				.start();
		System.out.println("gRPC server running on port " + port);
		Runtime.getRuntime().addShutdownHook(
	            new Thread(() -> {
	                server.shutdown();
	            })
	        );
		server.awaitTermination();
	}
}
