
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class Main extends JFrame {
    private Font font;
    private JPanel panelArbol;
    private JTextField texto;
    private RBT<Integer> rbt = new RBT<>();
    // Mapa de posiciones como atributo
    private Map<Nodo<Integer>, Point> posiciones = new HashMap<>();
    
    public Main() {
        super("graficar RBT");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(Color.BLUE);
        setLocationRelativeTo(null); // Centrar
        font = new Font("Arial", Font.BOLD, 50);
        setFont(font);

        //Panel para graficar el arbol
        panelArbol = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarArbol((Graphics2D) g);
            }
        };
        panelArbol.setBackground(Color.WHITE);
        this.add(panelArbol,BorderLayout.CENTER);

        //Botones de insertar y area de texto
        JPanel panel = new JPanel(); // por defecto FlowLayout
        panel.setLayout(new GridLayout(1,3));
        this.add(panel,BorderLayout.NORTH);
        JButton boton = new JButton("Insertar");
        boton.setFont(font);
        JButton botonBorrar = new JButton("Eliminar");
        botonBorrar.setFont(font);
        boton.addActionListener(e -> this.dibujar());   
        botonBorrar.addActionListener(e -> this.eliminar());     
        texto = new JTextField(40);
        texto.setFont(font);
        texto.setHorizontalAlignment(JTextField.CENTER);
        panel.add(texto);
        panel.add(boton);
        
        panel.add(botonBorrar);
        setVisible(true);
    }

    public void calcularPosiciones(Nodo<Integer> nodo, int nivel, Map<Nodo<Integer>, Point> posiciones, int ancho, int alto, int x, int aa) {
        if (nodo == null) return;

        // márgenes para que no queden fuera
        int padding = 40;
        // distancia mínima entre niveles (evita que crezca demasiado)
        int distancia = Math.max(20, (ancho / (nivel + 1)) / 2);

        // calcular Y y limitar dentro del área
        int y = (alto / aa) * nivel;
        y = Math.max(padding, Math.min(alto - padding, y));

        // limitar X dentro de los márgenes
        int xClamped = Math.max(padding, Math.min(ancho - padding, x));

        posiciones.put(nodo, new Point(xClamped, y));

        calcularPosiciones(nodo.left, nivel + 1, posiciones, ancho, alto, xClamped - distancia, aa);
        calcularPosiciones(nodo.right, nivel + 1, posiciones, ancho, alto, xClamped + distancia, aa);
    }

        public void dibujar() {
        // validación simple de entrada
        String txt = texto.getText();
        if (txt == null || txt.trim().isEmpty()) return;
        int value;
        try {
            value = Integer.parseInt(txt.trim());
        } catch (NumberFormatException ex) {
            // podrías mostrar un diálogo aquí
            return;
        }

        // 1) Insertar en el árbol
        rbt.insert(value);

        // 2) Calcular 'aa' de forma segura (evita log(0) / NaN)
        int nodeCount = Math.max(1, rbt.size);
        int aa = (int) Math.ceil(Math.log(nodeCount) / Math.log(2));
        aa = Math.max(aa, 1) + 2;

        // 3) Recalcular posiciones usando el tamaño real del panel
        int ancho = panelArbol.getWidth();
        int alto = panelArbol.getHeight();
        if (ancho <= 0 || alto <= 0) {
            ancho = 1000;
            alto = 600;
        }

        posiciones.clear();
        int xCentro = ancho / 2;
        calcularPosiciones(rbt.root,1, posiciones, ancho, alto, xCentro, aa);

        // 4) Repintar el panel en el hilo de EDT
        SwingUtilities.invokeLater(() -> panelArbol.repaint());
        
    }
    
    private void dibujarArbol(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diameter = 100;

        for (Map.Entry<Nodo<Integer>, Point> entry : posiciones.entrySet()) {
            Nodo<Integer> nodo = entry.getKey();
            Point p = entry.getValue();

            int x = p.x - diameter / 2;
            int y = p.y - diameter / 2;

            // Color del nodo
            g2.setColor(nodo.color); // asegúrate que nunca sea null
            g2.fillOval(x, y, diameter, diameter);

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(x, y, diameter, diameter);

            g2.setFont(font);
            String text = "" + nodo.elemento;
            FontMetrics fm = g2.getFontMetrics();
            int textX = x + (diameter - fm.stringWidth(text)) / 2;
            int textY = y + ((diameter - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(text, textX, textY);
        }
    }

    public void eliminar(){
    String txt = texto.getText();
    if (txt == null || txt.trim().isEmpty()) return;
    int value;
    try {
        value = Integer.parseInt(txt.trim());
    } catch (NumberFormatException ex) { return; }

    boolean removed = rbt.delete(value);

    if (!removed) {
        JOptionPane.showMessageDialog(this, "Valor no encontrado: " + value);
        return;
    }
    int nodeCount = Math.max(1, rbt.size);
    int aa = (int) Math.ceil(Math.log(nodeCount) / Math.log(2));
    aa = Math.max(aa, 1) + 2;

    int ancho = panelArbol.getWidth();
    int alto = panelArbol.getHeight();
    if (ancho <= 0 || alto <= 0) { ancho = 1000; alto = 600; }

    posiciones.clear();
    calcularPosiciones(rbt.root, 1, posiciones, ancho, alto, ancho / 2, aa);
    SwingUtilities.invokeLater(() -> panelArbol.repaint());
}

public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main();
            });
    }
}