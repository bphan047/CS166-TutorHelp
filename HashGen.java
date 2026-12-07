public class HashGen {
    public static void main(String[] args) {
        System.out.println(org.mindrot.jbcrypt.BCrypt.hashpw("password123", org.mindrot.jbcrypt.BCrypt.gensalt()));
    }
}
