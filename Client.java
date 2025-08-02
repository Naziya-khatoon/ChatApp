import java.awt.BorderLayout;
import java.awt.Font;
// import java.awt.TrayIcon.MessageType;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javax.swing.BorderFactory;
//import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

//Declear components


class Client extends JFrame {

    Socket socket;

    BufferedReader br;
    PrintWriter out;

    private JLabel heading=new JLabel("Client Area");
    private JTextArea messageArea=new JTextArea();
    private JTextField messageInput=new JTextField();
    private Font font=new Font("Roboto" ,Font.PLAIN,20);
    public Client(){
        try{
            System.out.println("Sending Request to server ");

            socket=new Socket("127.0.0.3" , 7689);
            System.out.println("Connection Done");

            br=new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out=new PrintWriter(socket.getOutputStream());

            createGUI();
            handleEvents();

            startReading();
            // startWriting();
        }
        catch(Exception e){

        }
    }
    private void handleEvents(){
        messageInput.addKeyListener(new KeyListener() {

            @Override
            public void keyTyped(KeyEvent e) {
            }

            @Override
            public void keyPressed(KeyEvent e) {
                
            }

            @Override
            public void keyReleased(KeyEvent e) {
               System.out.println("Key Relased " +e.getKeyCode());
               if(e.getKeyCode()==10){
                // System.out.println("You have press Enter button");
                String contentToSend=messageInput.getText();
                messageArea.append("Me : " + contentToSend + "\n");

                out.println(contentToSend);
                out.flush();
                messageInput.setText("");
                messageInput.requestFocus();

               }
            }
            
        });
    }

    private void createGUI(){
        this.setTitle("Client Message");
       this.setSize(400,300);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // coding for components
        heading.setFont(font);
        messageArea.setFont(font);
        messageInput.setFont(font);
      // heading.setIcon(new ImageIcon("clogo.png" ));
       heading.setHorizontalTextPosition(SwingConstants.NORTH_EAST);
       heading.setSize(100,50);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
         messageArea.setEditable(false);
        messageInput.setHorizontalAlignment(SwingConstants.CENTER);


        this.setLayout(new BorderLayout());

        //Adding the components to fram
        this.add(heading,BorderLayout.NORTH);
        JScrollPane jscrollPane=new  JScrollPane(messageArea);
        this.add(jscrollPane,BorderLayout.CENTER);
        this.add(messageInput,BorderLayout.SOUTH);




        this.setVisible(true);


    }

    public void startReading(){

        //thread read krke data rakhega
        Runnable r1=()->{              //lambda expression

            System.out.println("Reader started ");
            try{
                  
                while(true){

                    String msg=br.readLine();
                    if(msg.equals("exit")){
                        System.out.println("Server terminated the chat ");
                        JOptionPane.showMessageDialog(this , "Server Terminated the chat");
                        messageInput.setEnabled(false);
                        socket.close();
                        break;
                    }
                    messageArea.append("Server : " + msg + "\n");
                   // System.out.println("Server : " + msg);
                }
            }
            catch(Exception e){
                  //  e.printStackTrace();
                System.out.println("Connection is closed");

            }

        };
        new Thread(r1).start();



    }
     public void startWriting(){

        // thread data user se lega and after that send the data for client
        System.out.println("Writer Started....");
        Runnable r2=()->{
            while(!socket.isClosed()){
                try{
                    BufferedReader br1=new BufferedReader(new InputStreamReader(System.in));
                    String content=br1.readLine();
                    out.println(content);
                    out.flush();

                }
                catch(Exception e){
                    //e.printStackTrace();
                    System.out.println("Connection is closed");
                    
                }
            }
        };
        new Thread(r2).start();

    }


    public static void main(String args[]){
        System.out.println("Sending request to the server");

        new Client();

    }
    
}
