import java.net.URI;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkServiceException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.ListQueuesResponse;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

public class Venda {

	private static final Scanner scanner = new Scanner(System.in);
	private static final Gson gson = new Gson();
	private static final Logger logger = LoggerFactory.getLogger(Venda.class);

	private static final String ENDPOINT = System.getenv().getOrDefault("SQS_ENDPOINT", "http://localhost:4566");
	private static final String FILA_PEDIDOS_NOVOS = System.getenv().getOrDefault("FILA_PEDIDOS_NOVOS",
			ENDPOINT + "/000000000000/pedidos-novos");

	public static void main(String[] args) {
		StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider
				.create(AwsBasicCredentials.create("test", "test"));

		SqsClient sqsClient = SqsClient.builder()
				.credentialsProvider(credentialsProvider)
				.region(Region.US_EAST_1)
				.endpointOverride(URI.create(ENDPOINT))
				.build();

		try {
			logger.info("Conferindo filas disponiveis no SQS");
			ListQueuesResponse listQueues = sqsClient.listQueues();
			for (String queueUrl : listQueues.queueUrls()) {
				logger.info("Fila encontrada: " + queueUrl);
			}

			System.out.println("#######################################################");
			System.out.println("Portal de vendas - cadastro de novo pedido");

			System.out.print("Digite o codigo do produto: ");
			int codigo = scanner.nextInt();
			scanner.nextLine();

			System.out.print("Digite o nome do produto: ");
			String produto = scanner.nextLine();

			System.out.print("Digite a quantidade do produto: ");
			int quantidade = scanner.nextInt();

			System.out.print("Digite o valor do produto: ");
			double valor = scanner.nextDouble();

			Pedido novoPedido = new Pedido(codigo, produto, quantidade, valor, "CRIADO");
			String jsonPayload = gson.toJson(novoPedido);

			logger.info("Payload JSON criado: " + jsonPayload);

			SendMessageRequest request = SendMessageRequest.builder()
					.queueUrl(FILA_PEDIDOS_NOVOS)
					.messageBody(jsonPayload)
					.build();

			SendMessageResponse response = sqsClient.sendMessage(request);

			if (response.messageId() != null) {
				logger.info("Pedido enviado para a fila pedidos-novos");
				logger.info("Message ID: " + response.messageId());
			} else {
				logger.warn("O SQS nao retornou um identificador para a mensagem enviada.");
			}
		} catch (SdkClientException e) {
			logger.error("Erro no cliente. Motivo: " + e.getMessage());
		} catch (SdkServiceException e) {
			logger.error("Erro no servidor. Motivo: " + e.getMessage());
		}
	}
}
