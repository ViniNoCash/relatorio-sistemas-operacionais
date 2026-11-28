// Versão de comparação (não faz parte do material do Deitel): buffer de 1 posição
// protegido por monitor Java (synchronized + wait/notifyAll).
public class SynchronizedBuffer implements Buffer {
   private int buffer = -1;
   private boolean occupied = false;
   public synchronized void set(int value) {
      while (occupied) {
         System.err.println(Thread.currentThread().getName() + " tries to write. Buffer full. Producer waits.");
         try { wait(); } catch (InterruptedException e) { e.printStackTrace(); }
      }
      buffer = value; occupied = true;
      System.err.println(Thread.currentThread().getName() + " writes " + value);
      notifyAll();
   }
   public synchronized int get() {
      while (!occupied) {
         System.err.println(Thread.currentThread().getName() + " tries to read. Buffer empty. Consumer waits.");
         try { wait(); } catch (InterruptedException e) { e.printStackTrace(); }
      }
      occupied = false;
      System.err.println(Thread.currentThread().getName() + " reads " + buffer);
      notifyAll();
      return buffer;
   }
}
