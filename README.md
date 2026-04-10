# Servidor de Calculo Distribuido com Sockets e Multithreading

Projeto em Java que implementa:

- `CalculatorServer.java`: servidor TCP que aceita varios clientes ao mesmo tempo usando threads.
- `CalculatorClient.java`: cliente TCP interativo que envia expressoes matematicas e recebe o resultado.
- `ClientSimulator.java`: simulador de varios clientes em paralelo.
- `ThreadingDemo.java`: demonstracao focada em provar o multithreading.
- `ExpressionEvaluator.java`: parser das expressoes matematicas.

## Como funciona

1. O servidor fica escutando na porta `5000`.
2. Cada cliente conectado e atendido em uma thread separada.
3. O cliente envia uma expressao matematica por linha.
4. O servidor processa a expressao e devolve o resultado.

## Operacoes suportadas

- Soma: `2 + 3`
- Subtracao: `10 - 4`
- Multiplicacao: `6 * 7`
- Divisao: `10 / 2`
- Divisao inteira: `10 // 3`
- Modulo: `10 % 3`
- Potencia: `2 ** 5`
- Parenteses: `(2 + 3) * 4`

## Como compilar

```bash
javac *.java
```

## Como executar

Abra um terminal para o servidor:

```bash
java CalculatorServer
```

Abra outro terminal para um cliente manual:

```bash
java CalculatorClient 127.0.0.1 5000
```

## Exemplo de uso

```text
>>> 2 + 3
RESULTADO: 5

>>> (10 / 2) + 7
RESULTADO: 12

>>> 8 / 0
ERRO: Divisao por zero nao permitida.
```

## Como simular varios clientes em paralelo

Deixe o servidor rodando e, em outro terminal, execute:

```bash
java ClientSimulator 127.0.0.1 5000 300
```

O ultimo argumento e o atraso entre requisicoes, em milissegundos.

## Como demonstrar multithreading de forma visivel

Inicie o servidor com atraso artificial de 2000 ms por requisicao:

```bash
java CalculatorServer 2000
```

Em outro terminal, rode a demonstracao:

```bash
java ThreadingDemo 127.0.0.1 5000 5 2000
```

O servidor exibira varias threads diferentes processando clientes quase no mesmo instante, e a demo comparara o tempo observado com o tempo que seria esperado se tudo fosse sequencial.

## Observacoes para a apresentacao

- Cada cliente conectado e atendido em uma thread separada.
- O servidor registra conexao, requisicao, processamento, resposta e desconexao no terminal.
- A demonstracao com atraso artificial prova atendimento concorrente observando o tempo total.
