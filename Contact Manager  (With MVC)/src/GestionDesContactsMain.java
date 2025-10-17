import model.ContactManager;
import model.GroupManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class GestionDesContactsMain extends JFrame {

    private JPanel contentPane;
    private ContactManager contactSET = new ContactManager(); // shared contact manager
    private GroupManager groupManager = new GroupManager();   // shared group manager

    public GestionDesContactsMain() {
        super("Gestion Des Contacts");


        contactSET.readContacts();
        groupManager.readGroups();

        getContentPane().setLayout(null);
        setSize(800, 600);
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        JLabel lblNewLabel = new JLabel("Gestion Des Contacts");
        lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 27));
        lblNewLabel.setForeground(new Color(0, 128, 255));
        lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
        lblNewLabel.setBounds(250, 11, 300, 40);
        contentPane.add(lblNewLabel);

        JButton ContactsBTN = new JButton("Contacts");
        ContactsBTN.setBounds(34, 153, 89, 23);
        contentPane.add(ContactsBTN);

        JButton GroupsBTN = new JButton("Groups");
        GroupsBTN.setBounds(34, 265, 89, 23);
        contentPane.add(GroupsBTN);

        JPanel cyan_Panel = new JPanel();
        cyan_Panel.setBackground(Color.CYAN);
        cyan_Panel.setBounds(150, 80, 600, 450);
        contentPane.add(cyan_Panel);

        ContactsBTN.addActionListener((ActionEvent e) -> {
            Contacts contactsFrame = new Contacts(contactSET, groupManager);
            contactsFrame.setVisible(true);
        });

        GroupsBTN.addActionListener((ActionEvent e) -> {
            Groups groupsFrame = new Groups(contactSET, groupManager);
            groupsFrame.setVisible(true);
        });
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                GestionDesContactsMain frame = new GestionDesContactsMain();
                frame.setVisible(true);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
