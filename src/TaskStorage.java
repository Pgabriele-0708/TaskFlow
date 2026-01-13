import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;

public class TaskStorage {

    private static final String FILE_NAME = "tasks.db";

    public static ArrayList<Task> load() {
        ArrayList<Task> tasks = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return tasks;

        try (BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";", -1);

                if (parts.length == 4) {
                    boolean done = parts[0].equals("1");
                    Task.Prioridade pr = parsePrioridade(parts[1]);
                    String titulo = decode(parts[2]);
                    String desc = decode(parts[3]);

                    Task t = new Task(titulo, desc, pr);
                    t.concluida = done;
                    tasks.add(t);

                } else if (parts.length == 3) {
                    // compatibilidade com versão antiga
                    boolean done = parts[0].equals("1");
                    String titulo = decode(parts[1]);
                    String desc = decode(parts[2]);

                    Task t = new Task(titulo, desc, Task.Prioridade.MEDIA);
                    t.concluida = done;
                    tasks.add(t);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar: " + e.getMessage());
        }

        return tasks;
    }

    public static void save(ArrayList<Task> tasks) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, StandardCharsets.UTF_8))) {
            for (Task t : tasks) {
                String done = t.concluida ? "1" : "0";
                String pr = (t.prioridade == null) ? "MEDIA" : t.prioridade.name();

                String titulo = encode(t.titulo);
                String desc = encode(t.descricao);

                bw.write(done + ";" + pr + ";" + titulo + ";" + desc);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    private static Task.Prioridade parsePrioridade(String s) {
        try {
            return Task.Prioridade.valueOf(s);
        } catch (Exception e) {
            return Task.Prioridade.MEDIA;
        }
    }

    private static String encode(String s) {
        if (s == null) s = "";
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String b64) {
        if (b64 == null || b64.isEmpty()) return "";
        byte[] bytes = Base64.getDecoder().decode(b64);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
