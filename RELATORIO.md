# Relatório – Estudo de Caso 2: Produtor e Consumidor sem sincronização

**Autores:** Vinicius Marques da Silva e José Kaleb Joaquim Teixeira da Silva\
**Disciplina:** Sistemas Operacionais\
**Referências:** Deitel, Deitel & Choffnes, *Sistemas Operacionais*, cap. 5 (Estudo de Caso 2), e Carlos A. Maziero, *Sistemas Operacionais: Conceitos e Mecanismos* (capítulos sobre coordenação entre tarefas e problemas clássicos)

---

## 1. Objetivo

A proposta da atividade era executar as classes do Estudo de Caso 2 do Deitel, comparar o que acontece na prática com as amostras mostradas nos slides e explicar esse comportamento usando a teoria de sistemas operacionais. Além de rodar o programa várias vezes e guardar as saídas, também escrevemos uma versão sincronizada do buffer, para mostrar como o resultado muda quando as threads passam a ser coordenadas.

## 2. Como o programa funciona

O exemplo tem cinco classes:

- **Buffer** (Fig. 5.1): interface com dois métodos, `set` para gravar um valor e `get` para ler.
- **Producer** (Fig. 5.2): thread que repete quatro vezes o mesmo ciclo. Dorme um tempo aleatório entre 0 e 3 segundos e depois grava no buffer o número da vez (1, 2, 3 e 4).
- **Consumer** (Fig. 5.3): thread que também repete quatro vezes. Dorme um tempo aleatório entre 0 e 3 segundos, lê o buffer e soma o que leu. No final, imprime o total.
- **UnsynchronizedBuffer** (Fig. 5.4): o buffer em si. É só uma variável inteira que começa com -1. Não há `synchronized`, `wait` nem `notify`, ou seja, nenhum tipo de proteção.
- **SharedBufferTest** (Fig. 5.5): cria o buffer, cria as duas threads e chama `start()` em cada uma.

Se tudo acontecesse na ordem ideal, o produtor gravaria 1, o consumidor leria 1, o produtor gravaria 2, o consumidor leria 2, e assim por diante. No fim, o consumidor teria somado 1 + 2 + 3 + 4 = **10**.

O problema é que nada no código garante essa ordem. As duas threads só dividem uma variável, e cada uma segue no seu próprio ritmo, decidido pelos tempos de `sleep` sorteados e pelo escalonador.

Um detalhe que ajuda a entender a execução: o método `main` termina logo depois de chamar os dois `start()`. Mesmo assim, o programa continua rodando, porque a JVM só encerra quando todas as threads que não são daemon terminam. Quem "segura" o programa vivo são o produtor e o consumidor.

## 3. Nossas execuções

Rodamos o programa com o OpenJDK 21. Primeiro fizemos 8 execuções e guardamos as saídas completas. Depois fizemos mais 50 para ter uma ideia da frequência de cada resultado. Todas as saídas estão na pasta `amostras/`.

### Execução 1 – o consumidor terminou antes de o produtor começar

```
Consumer reads -1
Consumer reads -1
Consumer reads -1
Consumer reads -1
Consumer read values totaling: -4.
Terminating Consumer.
Producer writes 1
Producer writes 2
Producer writes 3
Producer writes 4
Producer done producing.
Terminating Producer.
```

![Execução 1 no terminal](imagens/execucao-01.png)

Aqui o consumidor sorteou tempos de espera bem curtos e o produtor, tempos longos. O consumidor leu quatro vezes o valor inicial (-1), que nem é um dado de verdade, e terminou com soma -4. Os quatro valores que o produtor gravou depois foram simplesmente perdidos.

### Execução 3 – o produtor atropelou o consumidor (soma 13)

```
Producer writes 1
Consumer reads 1
Producer writes 2
Producer writes 3
Producer writes 4
Producer done producing.
Terminating Producer.
Consumer reads 4
Consumer reads 4
Consumer reads 4
Consumer read values totaling: 13.
Terminating Consumer.
```

![Execução 3 no terminal](imagens/execucao-03.png)

Agora aconteceu o contrário. O produtor gravou 2, 3 e 4 em sequência, e o 2 e o 3 foram sobrescritos antes de alguém ler. Depois, o consumidor leu o 4 três vezes. A soma passou do esperado: 1 + 4 + 4 + 4 = 13.

### Execução 8 – um pouco de tudo (soma 2)

```
Consumer reads -1
Producer writes 1
Consumer reads 1
Consumer reads 1
Consumer reads 1
Consumer read values totaling: 2.
Terminating Consumer.
Producer writes 2
Producer writes 3
Producer writes 4
Producer done producing.
Terminating Producer.
```

![Execução 8 no terminal](imagens/execucao-08.png)

Nessa execução aparecem os três problemas de uma vez. O consumidor leu o -1 antes de existir qualquer dado, depois leu o valor 1 três vezes, e os valores 2, 3 e 4 nunca foram consumidos.

### Uma execução que "acertou" por acaso (soma 10)

```
Producer writes 1
Producer writes 2
Consumer reads 2
Consumer reads 2
Consumer reads 2
Producer writes 3
Producer writes 4
Producer done producing.
Terminating Producer.
Consumer reads 4
Consumer read values totaling: 10.
Terminating Consumer.
```

![Execução com soma 10 por coincidência](imagens/soma-10-por-coincidencia.png)

Essa foi a que mais nos chamou a atenção. O total deu 10, o valor esperado, mas a sequência está toda errada: o 1 e o 3 foram perdidos e o 2 foi lido três vezes. A conta 2 + 2 + 2 + 4 deu 10 por coincidência. Isso mostra que conferir só o resultado final não basta para dizer que um programa concorrente está correto.

### Resultado das 50 execuções

| Soma obtida | -2 | 0 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 | 15 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Nº de execuções | 1 | 2 | 5 | 3 | 7 | 4 | 2 | 8 | 1 | 2 | 4 | 4 | 3 | 2 | 2 |

- Apareceram 15 somas diferentes, de -2 a 15.
- Em 26 das 50 execuções, o consumidor leu pelo menos uma vez o -1 inicial.
- Só 2 execuções deram soma 10, e apenas 1 delas seguiu a ordem correta (grava 1, lê 1, grava 2, lê 2...). Ou seja, o comportamento certo apareceu em 1 de 50 tentativas.

## 4. Comparação com as amostras dos slides

As saídas de exemplo dos slides (Fig. 5.5) não são iguais às nossas, e nem teria como ser. Cada execução é uma das muitas ordens possíveis entre as duas threads. O que se repete são os **tipos de erro**, e todos eles apareceram nas nossas execuções:

1. **Ler antes de alguém escrever.** O consumidor lê o -1, que só existe como valor inicial.
2. **Ler o mesmo valor mais de uma vez.** O consumidor acorda antes de o produtor gravar um valor novo e lê de novo o antigo.
3. **Perder valores.** O produtor grava por cima de um valor que o consumidor ainda não leu.

O próprio Deitel diz que a saída varia de uma execução para outra, e as 50 execuções confirmam isso na prática.

Há também um detalhe mais sutil no código. No método `set`, a mensagem "Producer writes ..." é impressa **antes** da linha `buffer = value`. Como essas duas operações não acontecem juntas de forma atômica, pode acontecer de o log mostrar uma escrita que ainda não foi feita. Em outras palavras, até a saída na tela está sujeita à mesma disputa.

## 5. Explicação teórica

### Condição de disputa

Maziero define condição de disputa (*race condition*) como a situação em que o resultado de uma operação depende da ordem em que tarefas concorrentes acessam um recurso compartilhado. É exatamente o caso aqui. O recurso é a variável `buffer`, e a ordem dos acessos depende dos tempos sorteados e do escalonamento. Por isso o mesmo programa, com a mesma entrada, deu 15 resultados diferentes.

### Seção crítica e exclusão mútua

Os trechos de `set` e `get` que mexem em `buffer` são seções críticas: só uma thread deveria executá-los por vez. Como o `UnsynchronizedBuffer` não usa nenhum mecanismo de exclusão mútua, as operações das duas threads se intercalam livremente.

### Exclusão mútua não é suficiente

Mesmo que os métodos fossem só `synchronized`, o problema principal continuaria. Isso porque o produtor/consumidor, que Maziero apresenta como um dos problemas clássicos de coordenação, também precisa de sincronização por condição:

- o produtor só pode gravar quando o buffer estiver **vazio**;
- o consumidor só pode ler quando o buffer estiver **cheio**.

As soluções clássicas usam semáforos (um para vagas, um para itens e um mutex) ou monitores com variáveis de condição. Os três erros observados correspondem justamente a essas regras sendo desrespeitadas: ler com o buffer vazio, ler duas vezes o mesmo item e gravar com o buffer ainda cheio.

### Estados das threads e escalonamento

Quando uma thread chama `sleep`, ela sai do processador e fica suspensa. Ao final do tempo, volta para a fila de prontas e espera o escalonador. O programa não controla quando cada uma vai ganhar o processador de novo. Por isso a ordem entre produtor e consumidor é imprevisível, ou seja, a execução é não determinística. Deitel e Maziero tratam esse ponto da mesma forma.

## 6. Versão sincronizada (comparação)

Para comparar, escrevemos a classe `SynchronizedBuffer` (pasta `sincronizado/`). Ela usa um monitor Java: os métodos são `synchronized` e há uma variável `occupied` indicando se o buffer está cheio. Se o produtor encontra o buffer cheio, chama `wait()` e espera. Se o consumidor encontra o buffer vazio, também espera. Depois de cada operação, `notifyAll()` acorda quem estiver esperando. As classes `Producer` e `Consumer` são as mesmas do livro.

Uma das execuções:

```
Producer writes 1
Consumer reads 1
Producer writes 2
Consumer reads 2
Producer writes 3
Producer tries to write. Buffer full. Producer waits.
Consumer reads 3
Producer writes 4
Producer done producing.
Terminating Producer.
Consumer reads 4
Consumer read values totaling: 10.
Terminating Consumer.
```

![Versão sincronizada no terminal](imagens/sincronizado-01.png)

Nas três vezes em que rodamos essa versão, a soma foi sempre 10 e os valores foram lidos na ordem certa. Os tempos de espera continuam aleatórios, e dá para ver nas mensagens de "waits" que às vezes uma thread chega cedo demais. A diferença é que agora ela espera em vez de seguir em frente, e o resultado não depende mais da sorte.

## 7. Conclusão

Executar o Estudo de Caso 2 deixou bem claro na prática o que a teoria diz. Duas threads que compartilham dados sem nenhuma coordenação produzem resultados imprevisíveis. O programa do livro quase nunca chegou ao resultado certo (1 em 50 execuções), e mesmo quando o total deu 10, nem sempre foi pelo motivo certo. Com exclusão mútua e espera por condição, que é o que um monitor oferece, o mesmo produtor e o mesmo consumidor passaram a funcionar corretamente em todas as execuções.
