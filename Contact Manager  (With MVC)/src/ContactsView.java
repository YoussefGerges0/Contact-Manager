// ✅ Corrected ContactsView.java
import model.Contact;
import model.MyObserver;
import model.PhoneNumber;
import model.Group;
import model.GroupManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ContactsView extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTextField FirstNameTXF;
    private JTextField LastNameTXF;
    private JTextField CityTXF;
    private JTable phoneTBL;
    private DefaultTableModel phoneTBLMDL;
    private Contact contact;

    private GroupManager groupManager;

    private JCheckBox[] groupCheckBoxes;

    public ContactsView(Contact selectedContact, GroupManager groupManager) {
        this.contact = selectedContact;
        this.groupManager = groupManager;
        groupManager.addObserver(this);

        setTitle("View Contact");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 750);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel titleLBL = new JLabel("View Contact");
        titleLBL.setFont(new Font("Tahoma", Font.PLAIN, 30));
        titleLBL.setForeground(new Color(255, 0, 0));
        titleLBL.setBounds(10, 105, 300, 50);
        contentPane.add(titleLBL);

        JLabel gestionLBL = new JLabel("Gestion des Contacts");
        gestionLBL.setForeground(new Color(0, 128, 255));
        gestionLBL.setFont(new Font("Tahoma", Font.PLAIN, 35));
        gestionLBL.setBounds(245, 22, 357, 43);
        contentPane.add(gestionLBL);

        JLabel FirstNameLBL = new JLabel("First Name");
        FirstNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        FirstNameLBL.setBounds(322, 92, 96, 25);
        contentPane.add(FirstNameLBL);

        JLabel LastNameLBL = new JLabel("Last Name");
        LastNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        LastNameLBL.setBounds(322, 123, 96, 23);
        contentPane.add(LastNameLBL);

        FirstNameTXF = new JTextField();
        FirstNameTXF.setBounds(428, 98, 245, 20);
        FirstNameTXF.setEditable(false);
        contentPane.add(FirstNameTXF);

        LastNameTXF = new JTextField();
        LastNameTXF.setBounds(428, 128, 245, 20);
        LastNameTXF.setEditable(false);
        contentPane.add(LastNameTXF);

        JLabel CityLBL = new JLabel("City");
        CityLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        CityLBL.setBounds(322, 157, 46, 25);
        contentPane.add(CityLBL);

        CityTXF = new JTextField();
        CityTXF.setBounds(376, 163, 297, 20);
        CityTXF.setEditable(false);
        contentPane.add(CityTXF);

        JLabel PhoneLBL = new JLabel("Phone Numbers");
        PhoneLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        PhoneLBL.setBounds(474, 194, 145, 14);
        contentPane.add(PhoneLBL);

        Object[] columnNames = {"Region Code", "Phone Number"};
        phoneTBLMDL = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        phoneTBL = new JTable(phoneTBLMDL);
        JScrollPane scrollPane = new JScrollPane(phoneTBL,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBounds(388, 230, 285, 157);
        contentPane.add(scrollPane);

        JLabel groupsLBL = new JLabel("Groups");
        groupsLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        groupsLBL.setBounds(388, 400, 100, 25);
        contentPane.add(groupsLBL);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                groupManager.removeObserver(ContactsView.this);
            }
        });

        updateUIFromContact();
    }

    public void refreshContact(Contact updatedContact) {
        this.contact = updatedContact;
        updateUIFromContact();
    }

    private void updateUIFromContact() {
        FirstNameTXF.setText(contact.getFirstName());
        LastNameTXF.setText(contact.getLastName());
        CityTXF.setText(contact.getCity());

        phoneTBLMDL.setRowCount(0);
        for (PhoneNumber phone : contact.getPhoneNumberSET()) {
            phoneTBLMDL.addRow(new Object[]{phone.getNumber(), phone.getType()});
        }

        if (groupCheckBoxes != null) {
            for (JCheckBox cb : groupCheckBoxes) {
                contentPane.remove(cb);
            }
        }

        int startX = 388;
        int startY = 430;
        int spacingY = 30;

        java.util.List<Group> groupsList = new java.util.ArrayList<>(groupManager.getGroupSET());

        groupCheckBoxes = new JCheckBox[groupsList.size() > 0 ? groupsList.size() : 1];

        boolean contactInAnyGroup = false;
        if (groupsList.size() > 0) {
            for (int i = 0; i < groupsList.size(); i++) {
                Group group = groupsList.get(i);
                boolean inGroup = group.getContacts().contains(contact);
                if (inGroup) {
                    contactInAnyGroup = true;
                }
                JCheckBox cb = new JCheckBox(group.getName(), inGroup);
                cb.setEnabled(false); // view-only
                cb.setBounds(startX, startY + i * spacingY, 200, 25);
                contentPane.add(cb);
                groupCheckBoxes[i] = cb;
            }
        }

        if (!contactInAnyGroup) {
            JCheckBox noGroupCB = new JCheckBox("No groups", true);
            noGroupCB.setEnabled(false);
            noGroupCB.setBounds(startX, startY, 200, 25);
            contentPane.add(noGroupCB);
            groupCheckBoxes[0] = noGroupCB;
        }

        contentPane.revalidate();
        contentPane.repaint();
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::updateUIFromContact);
    }
}
