import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class AnalisadorCredito {

	private static final Gson gson = new Gson();
	private static final Logger logger = LoggerFactory.getLogger(AnalisadorCredito.class);

	private static final String ENDPOINT = System.getenv().getOrDefault("SQS_ENDPOINT", "http://localhost:4566");
	private static final String FILA_NOVOS = System.getenv().getOrDefault("FILA_PEDIDOS_NOVOS",
			ENDPOINT + "/000000000000/pedidos-novos");
	private static final String FILA_APROVADOS = System.getenv().getOrDefault("FILA_PEDIDOS_APROVADOS",
			ENDPOINT + "/000000000000/pedidos-aprovados");

	public static void main(String[] args) {
		StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider
				.create(AwsBasicCredentials.create("test", "test"));

		SqsClient sqsClient = SqsClient.builder()
				.credentialsProvider(credentialsProvider)
				.region(Region.US_EAST_1)
				.endpointOverride(URI.create(ENDPOINT))
				.build();

		logger.info("Analisador de credito iniciado. Aguardando pedidos novos...");

		while (true) {
			try {
				ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
						.queueUrl(FILA_NOVOS)
						.maxNumberOfMessages(10)
						.waitTimeSeconds(20)
						.build();

				List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();

				for (Message msg : messages) {
					logger.info("Pedido recebido para analise: " + msg.body());

					Pedido pedido = gson.fromJson(msg.body(), Pedido.class);
					if (!"CRIADO".equalsIgnoreCase(pedido.getStatus())) {
						logger.warn("Pedido chegou com status diferente de CRIADO: " + pedido.getStatus());
					}

					pedido.setStatus("APROVADO");
					String jsonAprovado = gson.toJson(pedido);

					SendMessageRequest sendRequest = SendMessageRequest.builder()
							.queueUrl(FILA_APROVADOS)
							.messageBody(jsonAprovado)
							.build();

					sqsClient.sendMessage(sendRequest);
					logger.info("Credito aprovado. Pedido enviado para pedidos-aprovados.");

					DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
							.queueUrl(FILA_NOVOS)
							.receiptHandle(msg.receiptHandle())
							.build();

					sqsClient.deleteMessage(deleteRequest);
					logger.info("Evento original removido da fila pedidos-novos.");
				}
			} catch (Exception e) {
				logger.error("Erro durante o processamento: " + e.getMessage());
			}
		}
	}
}
