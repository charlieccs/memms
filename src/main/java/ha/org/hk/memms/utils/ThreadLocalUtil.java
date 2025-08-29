package ha.org.hk.memms.utils;

public class ThreadLocalUtil {
    private static final ThreadLocal threadLocal = new ThreadLocal();

    public  static <T> T get(){ return (T) threadLocal.get();}

    public static void set(Object id){ threadLocal.set(id);}

    public static void remove(){ threadLocal.remove();}

}
