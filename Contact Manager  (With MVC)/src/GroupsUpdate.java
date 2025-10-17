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
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class GroupsUpdate extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTextField GroupNameTXF;
    private JTextField DescriptionTXF;
    private JTable table;
    private DefaultTableModel tableModel;

    private GroupManager groupManager;
    private ContactManager contactManager;
    private Group selectedGroup;
    private List<Contact> contactList = new ArrayList<>();

    public GroupsUpdate(ContactManager contactManager, GroupManager groupManager, Group group) {
        this.contactManager = contactManager;
        this.groupManager = groupManager;
        this.selectedGroup = group;

        contactManager.addObserver(this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 600);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNewLabel = new JLabel("Update Group");
        lblNewLabel.setForeground(new Color(255, 0, 0));
        lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 25));
        lblNewLabel.setBounds(10, 126, 164, 38);
        contentPane.add(lblNewLabel);

        JLabel GestionDesContactsLBL = new JLabel("Gestion Des Contacts");
        GestionDesContactsLBL.setForeground(new Color(0, 0, 255));
        GestionDesContactsLBL.setFont(new Font("Tahoma", Font.PLAIN, 30));
        GestionDesContactsLBL.setBounds(234, 11, 301, 38);
        contentPane.add(GestionDesContactsLBL);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(0, 255, 255));
        panel.setBounds(182, 61, 87, 489);
        contentPane.add(panel);

        JLabel GroupNameLBL = new JLabel("Group Name");
        GroupNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 15));
        GroupNameLBL.setBounds(312, 75, 95, 14);
        contentPane.add(GroupNameLBL);

        JLabel DescriptionLBL = new JLabel("Description");
        DescriptionLBL.setFont(new Font("Tahoma", Font.PLAIN, 15));
        DescriptionLBL.setBounds(312, 144, 95, 14);
        contentPane.add(DescriptionLBL);

        GroupNameTXF = new JTextField();
        GroupNameTXF.setBounds(433, 74, 230, 20);
        contentPane.add(GroupNameTXF);
        GroupNameTXF.setColumns(10);

        DescriptionTXF = new JTextField();
        DescriptionTXF.setBounds(433, 141, 230, 20);
        contentPane.add(DescriptionTXF);
        DescriptionTXF.setColumns(10);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(354, 230, 315, 286);
        contentPane.add(scrollPane);

        tableModel = new DefaultTableModel(new Object[]{"Contact Name", "City", "In Group"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 2 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        table = new JTable(tableModel);
        scrollPane.setViewportView(table);

        JButton SaveGroupBTN = new JButton("Save Group");
        SaveGroupBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        SaveGroupBTN.setBounds(364, 527, 115, 23);
        contentPane.add(SaveGroupBTN);

        JButton CancelBTN = new JButton("Cancel");
        CancelBTN.setBounds(548, 527, 89, 23);
        contentPane.add(CancelBTN);

        SaveGroupBTN.addActionListener(this::saveGroup);
        CancelBTN.addActionListener(e -> dispose());

        populateFields();
        loadContacts();
    }

    private void populateFields() {
        GroupNameTXF.setText(selectedGroup.getName());
        DescriptionTXF.setText(selectedGroup.getDescription());
    }

    private void loadContacts() {
        contactList.clear();
        tableModel.setRowCount(0);
        TreeSet<Contact> contacts = contactManager.getContactSET();
        for (Contact c : contacts) {
            contactList.add(c);
            boolean isInGroup = selectedGroup.getContacts().contains(c);
            tableModel.addRow(new Object[]{c.getFirstName() + " " + c.getLastName(), c.getCity(), isInGroup});
        }
    }

    private void saveGroup(ActionEvent e) {
        String newName = GroupNameTXF.getText().trim();
        String newDesc = DescriptionTXF.getText().trim();

        if (newName.isEmpty() || newDesc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Group name and description are required.");
            return;
        }

        selectedGroup.setName(newName);
        selectedGroup.setDescription(newDesc);
        for (Contact c : new ArrayList<>(selectedGroup.getContacts())) {
            selectedGroup.removeContact(c);
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean checked = (Boolean) tableModel.getValueAt(i, 2);
            if (Boolean.TRUE.equals(checked)) {
                selectedGroup.addContact(contactList.get(i));
            }
        }

        groupManager.triggerUpdate();
        groupManager.writeGroups();
        JOptionPane.showMessageDialog(this, "Group updated successfully.");
        dispose();
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::loadContacts);
    }

    @Override
    public void dispose() {
        contactManager.removeObserver(this);
        super.dispose();
    }
}
