package mx.edu.itses.electrisidad.ct.mainproject.proyectin;

import com.panamahitek.PanamaHitek_Arduino;
import jssc.SerialPortEvent;
import jssc.SerialPortEventListener;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class InterfazArduino extends JFrame {

    PanamaHitek_Arduino arduino = new PanamaHitek_Arduino();
    String puerto = "COM6"; 
    
    JLabel titulo, estado, caja;
    JButton bConectar, bDesconectar, b1, b2, b3;

    // variable para controlar si hacemos caso a los sensores
    boolean enModoAutomatico = false;

    public InterfazArduino() {
      // vetntana 
        setTitle("Sistema Control v3");
        setSize(450, 600);
        setLayout(null);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(33, 37, 41));

               titulo = new JLabel("CONTROL DE SISTEM");
        titulo.setBounds(0, 20, 450, 20);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(titulo);

        // BOTON CONECTAR (al id del arduino)
        bConectar = new JButton("CONECTAR");
        bConectar.setBounds(85, 70, 200, 40);
        bConectar.setBackground(new Color(25, 135, 84)); 
        bConectar.setForeground(Color.WHITE);
        
        bConectar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    // Logica de conexion y escucha recibe la info 
                    arduino.arduinoRXTX(puerto, 9600, new SerialPortEventListener() {
                        @Override
                        public void serialEvent(SerialPortEvent spe) {
                            try {
                                if (arduino.isMessageAvailable()) {
                                    procesarDatos(arduino.printMessage().trim());
                                }
                            } catch (Exception ex) {}
                        }
                    });

                    // Activar interfas
                    bConectar.setEnabled(false);
                    bDesconectar.setEnabled(true);
                    b1.setEnabled(true);
                    b2.setEnabled(true);
                    b3.setEnabled(true);
                    estado.setText("Conectado");
                    estado.setForeground(Color.GREEN);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error al conectar");
                }
            }
        });
        add(bConectar);

        //  BOTON DESCONECTAR (el id de arduino)
        bDesconectar = new JButton("X");
        bDesconectar.setBounds(295, 70, 50, 40);
        bDesconectar.setBackground(Color.RED); 
        bDesconectar.setForeground(Color.WHITE);
        bDesconectar.setEnabled(false);
          bDesconectar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    arduino.killArduinoConnection();
                    bConectar.setEnabled(true);
                    bDesconectar.setEnabled(false);
                    b1.setEnabled(false);
                    b2.setEnabled(false);
                    b3.setEnabled(false);
                    caja.setBackground(new Color(45, 45, 45));
                    estado.setText("Desconectado");
                    estado.setForeground(Color.ORANGE);
                } catch (Exception ex) {}
            }
        });
        add(bDesconectar);

        estado = new JLabel("Esperando conexion");
        estado.setBounds(0, 115, 450, 20);
        estado.setForeground(Color.ORANGE);
        estado.setHorizontalAlignment(SwingConstants.CENTER);
        add(estado);
        
        JSeparator sep = new JSeparator();
        sep.setBounds(40, 145, 360, 10);
        add(sep);

        //  BOTON 1: MANUAL para ordenar al arduino
        b1 = new JButton("1. abrir pluma MANUAL");
        b1.setBounds(65, 165, 310, 40);
        b1.setBackground(new Color(13, 110, 253)); 
        b1.setForeground(Color.WHITE);
        b1.setEnabled(false);
        
        b1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    enModoAutomatico = false; // ignorar sensores al momneto de estar activo
                    arduino.sendData("1");
                    
                    caja.setBackground(Color.BLUE);
                    estado.setText("Moviendo Servo");
                    estado.setForeground(Color.CYAN);
                } catch (Exception ex) {}
            }
        });
        add(b1);
       // BOTON 2 ALARMA para activar el buzzer
        b2 = new JButton("2. ACTIVAR alarma");
        b2.setBounds(65, 225, 310, 40);
        b2.setBackground(new Color(13, 110, 253)); 
        b2.setForeground(Color.WHITE);
        b2.setEnabled(false);
        
        b2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    enModoAutomatico = false; // ignorar sensores al estar en uso
                    arduino.sendData("2");
                    
                    caja.setBackground(Color.RED);
                    estado.setText("Sonando Buzzer");
                    estado.setForeground(Color.YELLOW);
                } catch (Exception ex) {}
            }
        });
        add(b2);
  //  BOTON 3 AUTOMATICO que funcione sin recibir instrucciones
        b3 = new JButton("3. MODO descanso");
        b3.setBounds(65, 285, 310, 40);
        b3.setBackground(new Color(13, 110, 253)); 
        b3.setForeground(Color.WHITE);
        b3.setEnabled(false);
        
        b3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    arduino.sendData("3");
                    enModoAutomatico = true; // hacer caso a sensores
                    
                    caja.setBackground(new Color(0, 100, 0)); 
                    estado.setText("Modo Automatico");
                    estado.setForeground(Color.WHITE);
                } catch (Exception ex) {}
            }
        });
        add(b3);

        // CAJA VISUAL 
        caja = new JLabel();
        caja.setBounds(125, 350, 200, 200);
        caja.setOpaque(true);
        caja.setBackground(new Color(45, 45, 45));
        caja.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2)); 
        add(caja);
    }
    // COLORES 
    public void procesarDatos(String mensaje) {
        if (!enModoAutomatico) return;

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                switch (mensaje) {
                    case "ESPERANDO": 
                        caja.setBackground(new Color(57, 255, 20)); // Verde 
                        break;
                        
                    case "OSCURIDAD": 
                    case "MOVIENDO": 
                        caja.setBackground(Color.BLUE); 
                        break;
                        
                    case "ALARMA": 
                        caja.setBackground(Color.RED); 
                        break;
                }
            }
        });
    }
  public static void main(String[] args) {
        new InterfazArduino().setVisible(true);
    }
}