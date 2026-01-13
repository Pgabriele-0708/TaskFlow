import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

public class TaskFlowApp {

    private final ArrayList<Task> tarefas = new ArrayList<>();

    // Lista exibida (filtrada)
    private final DefaultListModel<Task> listModel = new DefaultListModel<>();
    private final JList<Task> list = new JList<>(listModel);

    // Campos do formulário (criar)
    private JTextField tituloField;
    private JTextArea descArea;
    private JComboBox<Task.Prioridade> prioridadeBox;

    // Filtros
    private JComboBox<String> statusFilterBox;
    private JComboBox<String> prioridadeFilterBox;

    // Detalhes
    private JLabel statusLabel;
    private JTextArea detalhesArea;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskFlowApp().criarTela());
    }

    private void criarTela() {
        carregarDoArquivo();

        JFrame frame = new JFrame("TaskFlow");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(860, 560);
        frame.setLocationRelativeTo(null);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salvarNoArquivo();
            }
        });

        // ===== Painel esquerdo (criar tarefa + filtros) =====
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 8, 8));

        // Título
        tituloField = new JTextField();
        JPanel row1 = new JPanel(new BorderLayout(8, 8));
        row1.add(new JLabel("Título:"), BorderLayout.WEST);
        row1.add(tituloField, BorderLayout.CENTER);

        // Prioridade (criar)
        prioridadeBox = new JComboBox<>(Task.Prioridade.values());
        prioridadeBox.setSelectedItem(Task.Prioridade.MEDIA);
        JPanel row2 = new JPanel(new BorderLayout(8, 8));
        row2.add(new JLabel("Prioridade:"), BorderLayout.WEST);
        row2.add(prioridadeBox, BorderLayout.CENTER);

        // Descrição
        descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        JPanel row3 = new JPanel(new BorderLayout(8, 8));
        row3.add(new JLabel("Descrição:"), BorderLayout.NORTH);
        row3.add(new JScrollPane(descArea), BorderLayout.CENTER);

        formPanel.add(row1);
        formPanel.add(row2);
        formPanel.add(row3);

        // Botões
        JButton addBtn = new JButton("Adicionar");
        JButton editBtn = new JButton("Editar");
        JButton doneBtn = new JButton("Concluir");
        JButton removeBtn = new JButton("Remover");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(doneBtn);
        btnPanel.add(removeBtn);

        // Filtros
        statusFilterBox = new JComboBox<>(new String[]{"Todas", "Pendentes", "Concluídas"});
        prioridadeFilterBox = new JComboBox<>(new String[]{"Todas", "Alta", "Média", "Baixa"});

        JPanel filtersPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        JPanel f1 = new JPanel(new BorderLayout(8, 8));
        f1.add(new JLabel("Filtro status:"), BorderLayout.WEST);
        f1.add(statusFilterBox, BorderLayout.CENTER);

        JPanel f2 = new JPanel(new BorderLayout(8, 8));
        f2.add(new JLabel("Filtro prioridade:"), BorderLayout.WEST);
        f2.add(prioridadeFilterBox, BorderLayout.CENTER);

        filtersPanel.add(f1);
        filtersPanel.add(f2);

        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);
        leftPanel.add(filtersPanel, BorderLayout.NORTH);

        // ===== Painel direito (lista + detalhes) =====
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        aplicarCoresNaLista();

        JScrollPane listScroll = new JScrollPane(list);

        statusLabel = new JLabel("Selecione uma tarefa...");
        detalhesArea = new JTextArea();
        detalhesArea.setEditable(false);
        detalhesArea.setLineWrap(true);
        detalhesArea.setWrapStyleWord(true);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.add(statusLabel, BorderLayout.NORTH);
        rightPanel.add(listScroll, BorderLayout.CENTER);
        rightPanel.add(new JScrollPane(detalhesArea), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(420);

        frame.add(split);

        // ===== Eventos =====
        addBtn.addActionListener(e -> adicionar());
        editBtn.addActionListener(e -> editarSelecionada());
        doneBtn.addActionListener(e -> concluirSelecionada());
        removeBtn.addActionListener(e -> removerSelecionada());

        list.addListSelectionListener(e -> atualizarDetalhes());

        // Quando mudar filtro, atualiza lista
        statusFilterBox.addActionListener(e -> atualizarListaFiltrada());
        prioridadeFilterBox.addActionListener(e -> atualizarListaFiltrada());

        // Carrega lista inicial
        atualizarListaFiltrada();

        frame.setVisible(true);
    }

    // ===== Persistência =====
    private void carregarDoArquivo() {
        tarefas.clear();
        tarefas.addAll(TaskStorage.load());
    }

    private void salvarNoArquivo() {
        TaskStorage.save(tarefas);
    }

    // ===== CRUD =====
    private void adicionar() {
        String titulo = tituloField.getText().trim();
        String desc = descArea.getText().trim();
        Task.Prioridade pr = (Task.Prioridade) prioridadeBox.getSelectedItem();

        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Digite um título.");
            return;
        }

        Task t = new Task(titulo, desc, pr);
        tarefas.add(t);

        salvarNoArquivo();

        tituloField.setText("");
        descArea.setText("");
        prioridadeBox.setSelectedItem(Task.Prioridade.MEDIA);
        tituloField.requestFocus();

        atualizarListaFiltrada();
    }

    private void editarSelecionada() {
        Task t = getTarefaSelecionada();
        if (t == null) {
            JOptionPane.showMessageDialog(null, "Selecione uma tarefa para editar.");
            return;
        }

        String novoTitulo = JOptionPane.showInputDialog("Novo título:", t.titulo);
        if (novoTitulo == null) return;
        novoTitulo = novoTitulo.trim();
        if (novoTitulo.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Título não pode ficar vazio.");
            return;
        }

        String novaDesc = JOptionPane.showInputDialog("Nova descrição:", t.descricao);
        if (novaDesc == null) return;

        Task.Prioridade novaPr = (Task.Prioridade) JOptionPane.showInputDialog(
                null,
                "Nova prioridade:",
                "Editar prioridade",
                JOptionPane.QUESTION_MESSAGE,
                null,
                Task.Prioridade.values(),
                t.prioridade
        );
        if (novaPr == null) return;

        t.titulo = novoTitulo;
        t.descricao = novaDesc;
        t.prioridade = novaPr;

        salvarNoArquivo();
        atualizarListaFiltrada();
        atualizarDetalhes();
        list.repaint();
    }

    private void concluirSelecionada() {
        Task t = getTarefaSelecionada();
        if (t == null) {
            JOptionPane.showMessageDialog(null, "Selecione uma tarefa.");
            return;
        }

        t.concluida = true;

        salvarNoArquivo();
        atualizarListaFiltrada();
        atualizarDetalhes();
        list.repaint();
    }

    private void removerSelecionada() {
        Task t = getTarefaSelecionada();
        if (t == null) {
            JOptionPane.showMessageDialog(null, "Selecione uma tarefa.");
            return;
        }

        tarefas.remove(t);

        salvarNoArquivo();
        atualizarListaFiltrada();
        atualizarDetalhes();
    }

    // ===== Seleção =====
    private Task getTarefaSelecionada() {
        int idx = list.getSelectedIndex();
        if (idx == -1) return null;
        return listModel.getElementAt(idx);
    }

    // ===== Detalhes =====
    private void atualizarDetalhes() {
        Task t = getTarefaSelecionada();
        if (t == null) {
            statusLabel.setText("Selecione uma tarefa...");
            detalhesArea.setText("");
            return;
        }

        statusLabel.setText(t.concluida ? "Status: Concluída ✅" : "Status: Pendente ⏳");
        detalhesArea.setText(
                "Título: " + t.titulo +
                        "\nPrioridade: " + t.prioridade +
                        "\n\nDescrição:\n" + t.descricao
        );
    }

    // ===== Filtros =====
    private void atualizarListaFiltrada() {
        Task selected = list.getSelectedValue();

        listModel.clear();

        String status = (String) statusFilterBox.getSelectedItem();
        String pr = (String) prioridadeFilterBox.getSelectedItem();

        for (Task t : tarefas) {
            if (!passaFiltroStatus(t, status)) continue;
            if (!passaFiltroPrioridade(t, pr)) continue;
            listModel.addElement(t);
        }

        // tenta manter seleção
        if (selected != null) {
            list.setSelectedValue(selected, true);
        }
    }

    private boolean passaFiltroStatus(Task t, String status) {
        if (status == null || status.equals("Todas")) return true;
        if (status.equals("Pendentes")) return !t.concluida;
        if (status.equals("Concluídas")) return t.concluida;
        return true;
    }

    private boolean passaFiltroPrioridade(Task t, String pr) {
        if (pr == null || pr.equals("Todas")) return true;
        return switch (pr) {
            case "Alta" -> t.prioridade == Task.Prioridade.ALTA;
            case "Média" -> t.prioridade == Task.Prioridade.MEDIA;
            case "Baixa" -> t.prioridade == Task.Prioridade.BAIXA;
            default -> true;
        };
    }

    // ===== Renderer com cores/bolinhas =====
    private void aplicarCoresNaLista() {
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (!(value instanceof Task)) return label;
                Task task = (Task) value;

                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

                Color bg;
                Color fg;
                String icon;

                if (task.concluida) {
                    icon = "✔";
                    fg = new Color(120, 120, 120);
                    bg = new Color(245, 245, 245);
                    label.setFont(label.getFont().deriveFont(Font.ITALIC));
                } else {
                    label.setFont(label.getFont().deriveFont(Font.PLAIN));

                    if (task.prioridade == Task.Prioridade.ALTA) {
                        icon = "🔴";
                        fg = new Color(160, 0, 0);
                        bg = new Color(255, 240, 240);
                    } else if (task.prioridade == Task.Prioridade.MEDIA) {
                        icon = "🟠";
                        fg = new Color(160, 110, 0);
                        bg = new Color(255, 250, 235);
                    } else {
                        icon = "🟢";
                        fg = new Color(0, 120, 0);
                        bg = new Color(240, 255, 240);
                    }
                }

                label.setText(icon + " " + task.titulo);

                if (isSelected) {
                    label.setBackground(new Color(45, 45, 55));
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(bg);
                    label.setForeground(fg);
                }

                return label;
            }
        });
    }
}
