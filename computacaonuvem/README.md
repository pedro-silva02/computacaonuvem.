# Pipeline de Pedidos com AWS SQS

Trabalho da disciplina Computacao em Nuvem: tres aplicacoes Java independentes se comunicam por filas SQS.

## Aplicacoes

- `sqsOneCompra`: le os dados do pedido pelo console, cria um JSON com status `CRIADO` e envia para `pedidos-novos`.
- `sqsTwoCredito`: consome `pedidos-novos`, altera o status para `APROVADO`, envia para `pedidos-aprovados` e remove a mensagem original.
- `sqsThreeLogistica`: consome `pedidos-aprovados`, registra a preparacao do produto e remove a mensagem da fila.

## Configuracao

Por padrao, o codigo usa LocalStack em `http://localhost:4566`.

Variaveis opcionais:

```powershell
$env:SQS_ENDPOINT="http://localhost:4566"
$env:FILA_PEDIDOS_NOVOS="http://localhost:4566/000000000000/pedidos-novos"
$env:FILA_PEDIDOS_APROVADOS="http://localhost:4566/000000000000/pedidos-aprovados"
```

As credenciais seguem o mesmo modelo do AWS CLI, via `ProfileCredentialsProvider`.

## Como compilar

Execute dentro de cada modulo:

```powershell
mvn test
```

## Como executar

Abra tres terminais, um para cada aplicacao.

Terminal 1:

```powershell
cd sqsThreeLogistica
mvn exec:java -Dexec.mainClass="SistemaLogistica"
```

Terminal 2:

```powershell
cd sqsTwoCredito
mvn exec:java -Dexec.mainClass="AnalisadorCredito"
```

Terminal 3:

```powershell
cd sqsOneCompra
mvn exec:java -Dexec.mainClass="Venda"
```

Ordem recomendada para demonstracao: iniciar logistica, iniciar credito e depois cadastrar um pedido no portal de vendas.
