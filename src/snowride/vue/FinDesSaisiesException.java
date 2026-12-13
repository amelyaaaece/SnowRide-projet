package snowride.vue;

/** Levée quand il n'y a plus rien à lire au clavier (fin d'un fichier de saisies). */
public class FinDesSaisiesException extends RuntimeException {
    public FinDesSaisiesException() { super("Fin des saisies"); }
}
