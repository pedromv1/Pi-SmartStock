import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class SmartStock extends JFrame {

    private static final String ARQUIVO_BANCO = "estoque.txt";
    private static final String SEPARADOR = ";";

    private JTextField txtNome, txtQtdAtual, txtQtdMinima, txtValidade;
    private JTable tabelaProdutos;
    private DefaultTableModel modeloProdutos;

    public SmartStock() {
        setTitle("SmartStock - Gestão de Estoque");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarBancoDeDadosTxt();

        JPanel painelPrincipal = new JPanel(new BorderLayout(15, 15));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel painelFormulario = new JPanel(new GridLayout(2, 4, 10, 10));
        painelFormulario.setBorder(BorderFactory.createTitledBorder("Novo Cadastro"));
        
        txtNome = new JTextField();
        txtQtdAtual = new JTextField();
        txtQtdMinima = new JTextField();
        txtValidade = new JTextField("AAAA-MM-DD");

        painelFormulario.add(new JLabel("Nome do Produto:"));
        painelFormulario.add(new JLabel("Qtd Atual:"));
        painelFormulario.add(new JLabel("Qtd Mínima:"));
        painelFormulario.add(new JLabel("Validade (AAAA-MM-DD):"));
        painelFormulario.add(txtNome);
        painelFormulario.add(txtQtdAtual);
        painelFormulario.add(txtQtdMinima);
        painelFormulario.add(txtValidade);

        JButton btnCadastrar = new JButton("Adicionar ao Estoque");
        btnCadastrar.setBackground(new Color(46, 204, 113));
        btnCadastrar.setForeground(Color.WHITE);
        btnCadastrar.addActionListener(e -> acaoCadastrar());

        String[] colunas = {"ID", "Nome", "Qtd Atual", "Qtd Mínima", "Data Validade"};
        modeloProdutos = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelaProdutos = new JTable(modeloProdutos);
        
        // APLICAÇÃO DO RENDERIZADOR PERSONALIZADO
        tabelaProdutos.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                int qtdAtual = Integer.parseInt(table.getValueAt(row, 2).toString());
                int qtdMinima = Integer.parseInt(value.toString());

                if (qtdAtual < qtdMinima && !isSelected) {
                    c.setForeground(Color.RED);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (!isSelected) {
                    c.setForeground(Color.BLACK);
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }
                return c;
            }
        });

        JScrollPane scrollTabela = new JScrollPane(tabelaProdutos);
        JButton btnDarBaixa = new JButton("Dar Baixa em Item Selecionado");
        btnDarBaixa.setBackground(new Color(231, 76, 60));
        btnDarBaixa.setForeground(Color.WHITE);
        btnDarBaixa.addActionListener(e -> acaoDarBaixa());

        JPanel painelSuperior = new JPanel(new BorderLayout(0, 10));
        painelSuperior.add(painelFormulario, BorderLayout.CENTER);
        painelSuperior.add(btnCadastrar, BorderLayout.SOUTH);

        painelPrincipal.add(painelSuperior, BorderLayout.NORTH);
        painelPrincipal.add(scrollTabela, BorderLayout.CENTER);
        painelPrincipal.add(btnDarBaixa, BorderLayout.SOUTH);

        add(painelPrincipal);
        atualizarTabelaProdutos();
    }

    private void inicializarBancoDeDadosTxt() { try { new File(ARQUIVO_BANCO).createNewFile(); } catch (IOException ignored) {} }

    private void cadastrarProduto(String nome, int qtdAtual, int qtdMinima, String validade) {
        try {
            List<String> linhas = Files.readAllLines(Paths.get(ARQUIVO_BANCO));
            int novoId = linhas.isEmpty() ? 1 : Integer.parseInt(linhas.get(linhas.size() - 1).split(SEPARADOR)[0]) + 1;
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_BANCO, true))) {
                writer.write(novoId + SEPARADOR + nome + SEPARADOR + qtdAtual + SEPARADOR + qtdMinima + SEPARADOR + validade);
                writer.newLine();
            }
            limparCampos();
            atualizarTabelaProdutos();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Erro ao salvar."); }
    }

    private void acaoCadastrar() {
        try {
            cadastrarProduto(txtNome.getText(), Integer.parseInt(txtQtdAtual.getText()), 
                             Integer.parseInt(txtQtdMinima.getText()), txtValidade.getText());
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Verifique os dados numéricos."); }
    }

    private void acaoDarBaixa() {
        int row = tabelaProdutos.getSelectedRow();
        if (row == -1) return;
        String input = JOptionPane.showInputDialog("Quantidade a reduzir:");
        if (input == null) return;
        try {
            int idAlvo = Integer.parseInt(tabelaProdutos.getValueAt(row, 0).toString());
            int reduzir = Integer.parseInt(input);
            processarBaixa(idAlvo, reduzir);
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Entrada inválida."); }
    }

    private void processarBaixa(int idAlvo, int quantidade) throws IOException {
        Path path = Paths.get(ARQUIVO_BANCO);
        List<String> linhas = Files.readAllLines(path);
        List<String> novasLinhas = new ArrayList<>();
        for (String linha : linhas) {
            String[] d = linha.split(SEPARADOR);
            if (Integer.parseInt(d[0]) == idAlvo) {
                int novaQtd = Integer.parseInt(d[2]) - quantidade;
                novasLinhas.add(d[0] + SEPARADOR + d[1] + SEPARADOR + novaQtd + SEPARADOR + d[3] + SEPARADOR + d[4]);
            } else { novasLinhas.add(linha); }
        }
        Files.write(path, novasLinhas);
        atualizarTabelaProdutos();
    }

    private void atualizarTabelaProdutos() {
        modeloProdutos.setRowCount(0);
        try {
            for (String linha : Files.readAllLines(Paths.get(ARQUIVO_BANCO))) {
                if(!linha.trim().isEmpty()) modeloProdutos.addRow(linha.split(SEPARADOR));
            }
        } catch (IOException ignored) {}
    }

    private void limparCampos() { txtNome.setText(""); txtQtdAtual.setText(""); txtQtdMinima.setText(""); txtValidade.setText("AAAA-MM-DD"); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartStock().setVisible(true));
    }
}