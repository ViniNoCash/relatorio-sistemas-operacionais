# Estudo de Caso 2 – Produtor/Consumidor sem sincronização (Deitel, cap. 5)

**Autores:** Vinicius Marques da Silva e José Kaleb Joaquim Teixeira da Silva\
**Disciplina:** Sistemas Operacionais

Este repositório reúne os códigos do Estudo de Caso 2 do livro *Sistemas Operacionais* (Deitel, Deitel & Choffnes, capítulo 5), as saídas que obtivemos ao executá-los e um relatório explicando o comportamento observado.

## Estrutura

```
nao-sincronizado/   código original do livro (Figs. 5.1 a 5.5)
sincronizado/       versão de comparação que escrevemos, com synchronized + wait/notifyAll
amostras/           saídas das execuções, em texto
imagens/            prints das execuções usados no relatório
RELATORIO.md        relatório (versão para ler no GitHub)
RELATORIO.pdf       relatório em PDF
```

## Como executar no Windows

É preciso ter o JDK instalado e os comandos `javac` e `java` disponíveis no Prompt de Comando (testamos com o JDK 21).

Abra o Prompt de Comando na pasta do projeto.

Versão sem sincronização (a do livro):

```
cd nao-sincronizado
javac *.java
java SharedBufferTest
```

Versão sincronizada (para comparação):

```
cd sincronizado
javac *.java
java SynchronizedBufferTest
```

Para rodar várias vezes seguidas direto no Prompt de Comando:

```
for /L %i in (1,1,5) do java SharedBufferTest
```

## Como executar no Linux ou macOS

```bash
cd nao-sincronizado && javac *.java && java SharedBufferTest
```

## Créditos

Os arquivos em `nao-sincronizado/` e as cópias de `Buffer`, `Producer` e `Consumer` em `sincronizado/` são do livro de Deitel & Associates / Pearson Education e mantêm o aviso de copyright original. Eles estão aqui apenas para fins de estudo. `SynchronizedBuffer.java` e `SynchronizedBufferTest.java` foram escritos para este trabalho.

O relatório (`RELATORIO.md` e `RELATORIO.pdf`) é de autoria dos dois integrantes do grupo. Como o código do livro tem todos os direitos reservados, ele não é redistribuído com licença aberta: este repositório não declara licença e serve apenas como registro do trabalho acadêmico.
