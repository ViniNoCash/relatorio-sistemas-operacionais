// Classe de teste da versao sincronizada (nao faz parte do material original do Deitel).
// Usa as mesmas classes Producer e Consumer do estudo de caso, trocando apenas o buffer.
public class SynchronizedBufferTest {
   public static void main(String[] args) {
      Buffer shared = new SynchronizedBuffer();
      new Producer(shared).start();
      new Consumer(shared).start();
   }
}
