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

public class SistemaLogistica {

	private static final Gson gson = new Gson();
	private static final Logger logger = LoggerFactory.getLogger(SistemaLogistica.class);

	private static final String ENDPOINT = System.getenv().getOrDefault("SQS_ENDPOINT", "http://localhost:4566");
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

		logger.info("Sistema de logistica iniciado. Aguardando pedidos aprovados...");

		while (true) {
			try {
				ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
						.queueUrl(FILA_APROVADOS)
						.maxNumberOfMessages(10)
						.waitTimeSeconds(20)
						.build();

				List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();

				for (Message msg : messages) {
					Pedido pedido = gson.fromJson(msg.body(), Pedido.class);

					if (!"APROVADO".equalsIgnoreCase(pedido.getStatus())) {
						logger.warn("Pedido recebido na logistica sem status APROVADO: " + pedido.getStatus());
					}

					logger.info("Separacao do produto confirmada.");
					logger.info("Produto: " + pedido.getProduto() + " | Quantidade: " + pedido.getQuantidade()
							+ " | Valor unitario: " + pedido.getValor());
					logger.info("Status final do pedido: " + pedido.getStatus());

					DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
							.queueUrl(FILA_APROVADOS)
							.receiptHandle(msg.receiptHandle())
							.build();

					sqsClient.deleteMessage(deleteRequest);
					logger.info("Mensagem removida da fila pedidos-aprovados. Fluxo concluido.");
					logger.info("-------------------------------------------------------");
				}
			} catch (Exception e) {
				logger.error("Erro no Sistema de Logistica: " + e.getMessage());
			}
		}
	}
}
