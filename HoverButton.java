import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class HoverButton extends JButton {

    public HoverButton(String text){

        super(text);

        setFocusPainted(false);
        setBorderPainted(false);
        setBackground(UITheme.button);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){
                setBackground(UITheme.hover);
            }
            public void mouseExited(MouseEvent e){
                setBackground(UITheme.button);
            }
        });
    }
}
