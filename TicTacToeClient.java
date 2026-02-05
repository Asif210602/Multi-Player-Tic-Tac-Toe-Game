import javax.swing.JFrame;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Formatter;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import javax.swing.JScrollPane;
public class TicTacToeClient extends JFrame {
    private JTextField textfield;
    private JTextArea textarea;
    private JPanel boardpanel; 
    private JPanel panel;
    private Square[][] board=new Square[3][3];
    private Square currentSquare;
    private Socket con;
    private String myMark;
    private final int playerX=0;
    private final int playerO=1;
    private Scanner input;
    private Formatter output;
    private int myLocation;
    private static  int suspended;
    public TicTacToeClient()
    {
        setLayout(new BorderLayout());
        setSize(300, 300);
        textfield=new JTextField();
        add(textfield,BorderLayout.NORTH);
        textarea=new JTextArea(4,30);
        add(new JScrollPane(textarea),BorderLayout.SOUTH);
        boardpanel=new JPanel(new GridLayout(3,3,0,0));
        suspended=1;
        for(int i=0;i<3;i++)
        {
            for(int  j=0;j<3;j++)
            {
                final int x=i;
                final int y=j;
              board[x][y]=new Square(" ",x*3+y);
              board[x][y].addMouseListener(new MouseAdapter() {
                public void mouseReleased(MouseEvent e)
                {
                    currentSquare=board[x][y];
                    myLocation=x*3+y;  
                    output.format("%d\n",myLocation) ;
                    output.flush();  
                }
              });
              boardpanel.add(board[x][y]);
            } 
        }
        try{
            con=new Socket("localhost",12345);
        }
        catch(IOException e)
        {
            e.printStackTrace();
            System.exit(1);
        }
        panel=new JPanel();
        panel.add(boardpanel);
        add(panel,BorderLayout.CENTER);
        setVisible(true);
        setSize(300,300);
        try{
            output=new Formatter(con.getOutputStream());
            output.flush();
            input=new Scanner(con.getInputStream());     
        }
        catch(IOException e)
        {
            e.printStackTrace();
            System.exit(1);
        } 
       output.format("Got IO\n");
        output.flush();     
    }
    private void displayTextField(String message)
    {
        SwingUtilities.invokeLater(new Runnable(){
            public void run()
            {
                textfield.setText(message);
            }
        });
    }
    private void displayMessage(String message)
    {
        SwingUtilities.invokeLater(new Runnable(){
            public void run()
            {
                textarea.append("\n"+message);
            }
        });
    }
    private class Square extends JPanel
    {
        private int loc;
        private String mark;
        public Square(String mark,int loc)
        {
            this.loc=loc;
            this.mark=mark; 
        }
        public Dimension getPreferredSize()
        {
            return new Dimension(50,50);
        }
        public Dimension getMinimumSize()
        {
            return getPreferredSize();
        }
        private void setMark(String mark)
        {
            this.mark=mark;
            repaint();
        }
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g; 
            g2.setStroke(new BasicStroke(4));
            if(mark.equals(" "))
            g2.setColor(Color.BLACK);
            else if(mark.equals("X"))
            g2.setColor(Color.RED);
            else if(mark.equals("O"))
            g2.setColor(Color.GREEN);
            g2.drawRect(0, 0, 49, 49);
            g2.drawString(mark,23,23);
            
        }
    }
    public void run()
    { 
        while(true)
        {
            myMark=input.nextLine();
            if(myMark.equals("X")||myMark.equals("O"))
            break;
        }
        String message="";
        displayTextField(input.nextLine());
        suspended=0;
        while(true)
        {
            if(input.hasNext())
            {
                message=input.nextLine();
            }
            if(message.trim().equals("Opponent moved"))
            {
                int loc=Integer.parseInt(input.nextLine().toString());
                int x=loc/3;
                int y=loc%3;
                String opponentMark;
                displayMessage("Opponent Moved");
                if(myMark.equals("X"))
                {
                    opponentMark="O";
                }
                else
                {
                    opponentMark="X";   
                }
                board[x][y].setMark(opponentMark);
            }
            if(message.trim().equals("Valid move"))
            { 
                displayMessage("You moved");
               currentSquare.setMark(myMark); 
               
            }
            if(message.trim().equals("Invalid move.Try again."))
            { 
                displayMessage("Invalid move.Try again.");
                
            }
            if(message.trim().equals("You have won.")||message.trim().equals("You have lost."))
            { 
                displayMessage(message);
                break;
            }

        }
    }
    public static void main(String[] args)
   {
    TicTacToeClient obj=new TicTacToeClient();
    obj.run();
    obj.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    
   }

}
