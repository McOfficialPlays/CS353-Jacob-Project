package project.network;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import project.grpc.ComputeJobRequest;
import project.grpc.ComputeJobResponse;
import project.grpc.ComputeServiceGrpc;
import project.grpc.ComputeServiceGrpc.ComputeServiceBlockingStub;

public class ComputeClient {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ManagedChannel channel = Grpc.newChannelBuilder("localhost:50051", InsecureChannelCredentials.create()).build();

        try {
            ComputeServiceBlockingStub blockingStub = ComputeServiceGrpc.newBlockingStub(channel);

            while (true) {
                Path temporaryFile = null;
                String inputPath;

                System.out.println();
                System.out.println("=== Prime Factorization Engine ===");
                System.out.println("1. Use an existing input file");
                System.out.println("2. Enter numbers manually");
                System.out.println("3. Exit");
                System.out.print("Select an option: ");

                String choice = sc.nextLine().trim();

                // Exit option
                if (choice.equals("3")) {
                    System.out.println("Exiting Prime Factorization Engine.");
                    break;
                }

                try {

                    // Input File Logic
                    if (choice.equals("1")) {

                        System.out.print("Enter input file path: ");
                        inputPath = sc.nextLine().trim();

                        if (!Files.isRegularFile(Path.of(inputPath))) {
                            System.out.println("Input file does not exist.");
                            continue;
                        }

                    } else if (choice.equals("2")) {

                        System.out.print("Enter numbers separated by commas: ");
                        String numbers = sc.nextLine().trim();

                        if (!numbers.matches("\\s*[0-9]+\\s*(,\\s*[0-9]+\\s*)*")) {
                            System.out.println("Invalid number list.");
                            continue;
                        }
                        // Create a temporary input file
                        temporaryFile = Files.createTempFile(Path.of(".").toAbsolutePath(), "compute-input-",".txt");
                        Files.writeString(temporaryFile, numbers);
                        inputPath = temporaryFile.toString();

                    } else {
                        System.out.println("Invalid selection.");
                        continue;
                    }

                    System.out.print("Enter output file path: ");
                    String outputPath = sc.nextLine().trim();

                    if (outputPath.isEmpty()) {
                        System.out.println("Output path is required.");
                        continue;
                    }

                    ComputeJobRequest.Builder request =
                            ComputeJobRequest.newBuilder()
                                    .setInputPath(inputPath)
                                    .setOutputPath(outputPath);

                    System.out.print("Use custom delimiters? (y/n): ");
                    String custom = sc.nextLine().trim();

                    if (custom.equalsIgnoreCase("y")) {

                        System.out.print("Enter input/result delimiter: ");
                        String inputDelimiter = sc.nextLine();

                        System.out.print("Enter factor delimiter: ");
                        String factorDelimiter = sc.nextLine();

                        request.setInputResultDelimiter(inputDelimiter);
                        request.setResultDelimiter(factorDelimiter);
                    }

                    ComputeJobResponse response = blockingStub.submitJob(request.build());

                    if (response.getSuccess()) {

                        System.out.println("Computation completed successfully!");
                        System.out.println("Output file: " + outputPath);

                    } else {

                        System.out.println("Computation failed: " + response.getErrorMessage());
                    }

                } catch (StatusRuntimeException e) {
                    System.err.println("gRPC error: " + e.getStatus());
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                } finally {

                    // Clean up after each computation job
                    if (temporaryFile != null) {
                        try {
                            Files.deleteIfExists(temporaryFile);
                        } catch (Exception e) {
                            System.err.println("Could not delete temporary file: " + e.getMessage());
                        }
                    }
                }
            }

        } finally {
            // Clean up when the client exits
            channel.shutdown();
            sc.close();
        }
    }
}