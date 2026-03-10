import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

// ======================
// CLASSES BASE
// ======================

abstract class Personagem {
    protected String nome;
    protected int forca, agilidade, inteligencia, vida, vidaMaxima;

    public Personagem(String nome, int forca, int agilidade, int inteligencia, int vida) {
        this.nome = nome;
        this.forca = forca;
        this.agilidade = agilidade;
        this.inteligencia = inteligencia;
        this.vida = vida;
        this.vidaMaxima = vida;
    }

    public String getNome() { return nome; }
    public int getVida() { return vida; }
    public boolean estaVivo() { return vida > 0; }

    public void receberDano(int dano) {
        vida -= dano;
        if (vida < 0) vida = 0;
    }

    public void curar(int qtd) {
        vida += qtd;
        if (vida > vidaMaxima) vida = vidaMaxima;
    }

    public abstract int atacar();
}

// ======================
// CLASSES DE JOGADOR
// ======================

abstract class Aventureiro extends Personagem {
    protected int mana, manaMaxima;

    public Aventureiro(String nome, int forca, int agilidade, int inteligencia, int vida, int mana) {
        super(nome, forca, agilidade, inteligencia, vida);
        this.mana = mana;
        this.manaMaxima = mana;
    }

    public void recuperarItem(String tipo) {
        if (tipo.equals("vida")) {
            int cura = 10;
            curar(cura);
            JOptionPane.showMessageDialog(null, "Você usou uma poção e recuperou " + cura + " de vida!");
        } else if (tipo.equals("mana")) {
            int rec = 5;
            mana += rec;
            if (mana > manaMaxima) mana = manaMaxima;
            JOptionPane.showMessageDialog(null, "Você recuperou " + rec + " de mana!");
        }
    }

    public abstract String usarHabilidade(Personagem inimigo);
}

class Barbaro extends Aventureiro {
    public Barbaro(String nome) { super(nome, 8, 4, 2, 35, 5); }

    public int atacar() { return Dados.rolar(6) + forca; }

    public String usarHabilidade(Personagem inimigo) {
        if (mana < 1) return "Sem mana suficiente!";
        mana -= 1;
        int dano = (int) ((forca + Dados.rolar(8)) * 1.5);
        inimigo.receberDano(dano);
        return "Você entra em FÚRIA e causa " + dano + " de dano!";
    }
}

class Mago extends Aventureiro {
    public Mago(String nome) { super(nome, 3, 4, 9, 25, 10); }

    public int atacar() { return Dados.rolar(4) + forca; }

    public String usarHabilidade(Personagem inimigo) {
        if (mana < 2) return "Sem mana suficiente!";
        mana -= 2;
        int dano = inteligencia * 2 + Dados.rolar(6);
        inimigo.receberDano(dano);
        return "Você lança uma BOLA DE FOGO e causa " + dano + " de dano mágico!";
    }
}

class Arqueiro extends Aventureiro {
    public Arqueiro(String nome) { super(nome, 5, 8, 4, 28, 6); }

    public int atacar() { return Dados.rolar(6) + forca; }

    public String usarHabilidade(Personagem inimigo) {
        int chance = Dados.rolar(100);
        if (chance <= 70) {
            int dano = forca + Dados.rolar(10);
            inimigo.receberDano(dano);
            return "Você acerta um TIRO PRECISO causando " + dano + " de dano!";
        } else {
            return "Você errou o tiro!";
        }
    }
}

class Ladino extends Aventureiro {
    public Ladino(String nome) { super(nome, 5, 10, 3, 26, 6); }

    public int atacar() { return Dados.rolar(6) + forca; }

    public String usarHabilidade(Personagem inimigo) {
        int chance = Dados.rolar(100);
        if (chance <= 70) {
            int dano = agilidade + Dados.rolar(8);
            inimigo.receberDano(dano);
            return "Você executa um ATAQUE SOMBRIO e causa " + dano + " de dano!";
        } else {
            return "O inimigo esquivou do seu ataque!";
        }
    }
}

// ======================
// INIMIGOS
// ======================

class Inimigo extends Personagem {
    public Inimigo(String nome, int forca, int agilidade, int inteligencia, int vida) {
        super(nome, forca, agilidade, inteligencia, vida);
    }

    public int atacar() {
        return Dados.rolar(6) + forca;
    }
}

class Boss extends Inimigo {
    public Boss() {
        super("Dragão das Sombras", 10, 7, 8, 60);
    }

    public int atacar() {
        return Dados.rolar(10) + forca;
    }
}

// ======================
// DADOS
// ======================

class Dados {
    private static Random random = new Random();

    public static int rolar(int lados) {
        return random.nextInt(lados) + 1;
    }
}

// ======================
// JOGO
// ======================

public class MiniRPG extends JFrame {
    private JTextArea txtHistoria;
    private JButton btnEscolha1, btnEscolha2, btnAtacar, btnHabilidade, btnItem;
    private JLabel lblStatus;
    private Aventureiro jogador;
    private Personagem inimigo;
    private int fase = 0;

    public MiniRPG() {
        super("RPG - A Fuga de Eldoria");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        txtHistoria = new JTextArea();
        txtHistoria.setEditable(false);
        txtHistoria.setLineWrap(true);
        txtHistoria.setWrapStyleWord(true);
        add(new JScrollPane(txtHistoria), BorderLayout.CENTER);

        lblStatus = new JLabel("Bem-vindo ao RPG!");
        add(lblStatus, BorderLayout.NORTH);

        JPanel painelBotoes = new JPanel();
        btnEscolha1 = new JButton("Começar Jogo");
        btnEscolha2 = new JButton("Sair");
        btnAtacar = new JButton("Atacar");
        btnHabilidade = new JButton("Habilidade");
        btnItem = new JButton("Item");

        painelBotoes.add(btnEscolha1);
        painelBotoes.add(btnEscolha2);
        painelBotoes.add(btnAtacar);
        painelBotoes.add(btnHabilidade);
        painelBotoes.add(btnItem);
        add(painelBotoes, BorderLayout.SOUTH);

        // Eventos
        btnEscolha1.addActionListener(e -> escolha1());
        btnEscolha2.addActionListener(e -> System.exit(0));
        btnAtacar.addActionListener(e -> atacar());
        btnHabilidade.addActionListener(e -> usarHabilidade());
        btnItem.addActionListener(e -> usarItem());

        atualizarInterface(false);
        setVisible(true);
    }

    private void atualizarInterface(boolean combate) {
        btnAtacar.setEnabled(combate);
        btnHabilidade.setEnabled(combate);
        btnItem.setEnabled(combate);
    }

    private void escolha1() {
        if (fase == 0) {
            criarPersonagem();
        } else if (fase == 1) {
            iniciarCombate(new Inimigo("Lobo Selvagem", 6, 5, 2, 20));
        } else if (fase == 2) {
            iniciarCombate(new Inimigo("Orc Guerreiro", 8, 4, 3, 28));
        } else if (fase == 3) {
            iniciarCombate(new Boss());
        }
    }

    private void criarPersonagem() {
        String nome = JOptionPane.showInputDialog("Digite o nome do seu personagem:");
        if (nome == null || nome.isEmpty()) return;

        String[] classes = {"Bárbaro", "Mago", "Arqueiro", "Ladino"};
        String classe = (String) JOptionPane.showInputDialog(this, "Escolha sua classe:", 
            "Classe", JOptionPane.PLAIN_MESSAGE, null, classes, "Bárbaro");

        switch (classe) {
            case "Bárbaro": jogador = new Barbaro(nome); break;
            case "Mago": jogador = new Mago(nome); break;
            case "Arqueiro": jogador = new Arqueiro(nome); break;
            case "Ladino": jogador = new Ladino(nome); break;
        }

        txtHistoria.setText("Você é " + nome + ", um " + classe + " morador da vila de Eldoria.\n" +
                "Na calada da noite, um rugido ecoa... Criaturas sombrias estão invadindo!\n" +
                "Você precisa escapar vivo da vila!\n\nVocê corre pela estrada e encontra um inimigo!\n");
        lblStatus.setText("Vida: " + jogador.getVida() + " | Mana: " + jogador.mana);
        fase = 1;
        btnEscolha1.setText("Enfrentar o inimigo!");
    }

    private void iniciarCombate(Personagem inimigo) {
        this.inimigo = inimigo;
        txtHistoria.append("\nUm " + inimigo.getNome() + " aparece!\n");
        atualizarInterface(true);
        btnEscolha1.setEnabled(false);
    }

    private void atacar() {
        int chance = Dados.rolar(100);
        if (chance <= 75) {
            int dano = jogador.atacar();
            inimigo.receberDano(dano);
            txtHistoria.append("\nVocê ataca e causa " + dano + " de dano!");
        } else {
            txtHistoria.append("\nVocê errou o ataque!");
        }
        turnoInimigo();
    }

    private void usarHabilidade() {
        String resultado = jogador.usarHabilidade(inimigo);
        txtHistoria.append("\n" + resultado);
        turnoInimigo();
    }

    private void usarItem() {
        String[] opcoes = {"Poção de Vida", "Poção de Mana"};
        String escolha = (String) JOptionPane.showInputDialog(this, "Qual item deseja usar?",
                "Itens", JOptionPane.PLAIN_MESSAGE, null, opcoes, "Poção de Vida");
        if (escolha == null) return;
        jogador.recuperarItem(escolha.contains("Vida") ? "vida" : "mana");
        turnoInimigo();
    }

    private void turnoInimigo() {
        if (!inimigo.estaVivo()) {
            txtHistoria.append("\nVocê derrotou o " + inimigo.getNome() + "!");
            atualizarInterface(false);
            fase++;
            if (fase <= 3) {
                btnEscolha1.setEnabled(true);
                btnEscolha1.setText("Avançar");
                txtHistoria.append("\nVocê segue em frente...");
            } else {
                txtHistoria.append("\nParabéns! Você sobreviveu e escapou de Eldoria!");
            }
            return;
        }

        int chance = Dados.rolar(100);
        if (chance <= 80) {
            int dano = inimigo.atacar();
            jogador.receberDano(dano);
            txtHistoria.append("\n" + inimigo.getNome() + " ataca e causa " + dano + " de dano!");
        } else {
            txtHistoria.append("\n" + inimigo.getNome() + " erra o ataque!");
        }

        if (!jogador.estaVivo()) {
            txtHistoria.append("\nVocê foi derrotado... Fim da jornada.");
            atualizarInterface(false);
        }

        lblStatus.setText("Vida: " + jogador.getVida() + " | Mana: " + jogador.mana);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MiniRPG::new);
    }
}
