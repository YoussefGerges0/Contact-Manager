import model.Contact;
import model.ContactManager;
import model.Group;
import model.GroupManager;
import model.MyObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.TreeSet;

public class AddGroups extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTextField DescriptionTXF;
    private JTextField GroupNameTXF;
    private JTable AddContactTBL;
    private DefaultTableModel AddContactTBLMDL;

    private ContactManager contactManager;
    private GroupManager groupManager;
    private java.util.List<Contact> contactList = new java.util.ArrayList<>();

    public AddGroups(ContactManager contactManager, GroupManager groupManager, Groups groupsFrame) {
        this.contactManager = contactManager;
        this.groupManager = groupManager;

        // Register as observers
        contactManager.addObserver(this);
        groupManager.addObserver(this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 600);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel AddNewGroupLBL = new JLabel("Add new Group");
        AddNewGroupLBL.setForeground(Color.RED);
        AddNewGroupLBL.setFont(new Font("Tahoma", Font.PLAIN, 30));
        AddNewGroupLBL.setBounds(10, 115, 250, 37);
        contentPane.add(AddNewGroupLBL);

        JLabel GestionDesContactLBL = new JLabel("Gestion des Contacts");
        GestionDesContactLBL.setFont(new Font("Tahoma", Font.PLAIN, 35));
        GestionDesContactLBL.setForeground(Color.BLUE);
        GestionDesContactLBL.setBounds(268, 11, 345, 43);
        contentPane.add(GestionDesContactLBL);

        JLabel GroupNameLBL = new JLabel("Group name");
        GroupNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 25));
        GroupNameLBL.setBounds(310, 78, 149, 23);
        contentPane.add(GroupNameLBL);

        JLabel DescriptionLBL = new JLabel("Description");
        DescriptionLBL.setFont(new Font("Tahoma", Font.PLAIN, 25));
        DescriptionLBL.setBounds(315, 129, 144, 23);
        contentPane.add(DescriptionLBL);

        GroupNameTXF = new JTextField();
        GroupNameTXF.setBounds(481, 85, 191, 20);
        contentPane.add(GroupNameTXF);

        DescriptionTXF = new JTextField();
        DescriptionTXF.setBounds(476, 131, 196, 20);
        contentPane.add(DescriptionTXF);

        String[] groupColumns = {"Contact Name", "City", "Add to Group"};
        AddContactTBLMDL = new DefaultTableModel(groupColumns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 2 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };

        AddContactTBL = new JTable(AddContactTBLMDL);
        JScrollPane AddContactSCP = new JScrollPane(AddContactTBL);
        AddContactSCP.setBounds(349, 191, 323, 213);
        contentPane.add(AddContactSCP);

        JButton SaveBTN = new JButton("Save");
        SaveBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        SaveBTN.setBounds(412, 478, 89, 23);
        contentPane.add(SaveBTN);

        JButton CancelBTN = new JButton("Cancel");
        CancelBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        CancelBTN.setBounds(563, 478, 89, 23);
        contentPane.add(CancelBTN);

        loadContacts();

        SaveBTN.addActionListener((ActionEvent e) -> {
            String name = GroupNameTXF.getText().trim();
            String description = DescriptionTXF.getText().trim();

            if (name.isEmpty() || description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Group name and description are required.");
                return;
            }

            Group newGroup = new Group(name, description);

            for (int i = 0; i < AddContactTBLMDL.getRowCount(); i++) {
                Boolean isChecked = (Boolean) AddContactTBLMDL.getValueAt(i, 2);
                if (Boolean.TRUE.equals(isChecked)) {
                    Contact contact = contactList.get(i);
                    newGroup.addContact(contact);
                }
            }

            if (groupManager.addGroup(newGroup)) {
                JOptionPane.showMessageDialog(this, "Group '" + name + "' created successfully.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "A group with this name already exists.");
            }
        });

        CancelBTN.addActionListener(e -> dispose());

        // Remove observers when window closes
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                contactManager.removeObserver(AddGroups.this);
                groupManager.removeObserver(AddGroups.this);
            }
        });
    }

    private void loadContacts() {
        TreeSet<Contact> contacts = contactManager.getContactSET();
        for (Contact c : contacts) {
            contactList.add(c);
            AddContactTBLMDL.addRow(new Object[]{
                    c.getFirstName() + " " + c.getLastName(),
                    c.getCity(),
                    false
            });
        }
    }

    private void reloadContacts() {
        AddContactTBLMDL.setRowCount(0);
        contactList.clear();
        loadContacts();
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::reloadContacts);
    }
}
