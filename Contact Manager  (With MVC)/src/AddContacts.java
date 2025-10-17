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
import java.util.HashMap;
import java.util.Map;

public class AddContacts extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTextField firstNameTXF;
    private JTextField lastNameTXF;
    private JTextField cityTXF;
    private JTable phoneTBL;
    private DefaultTableModel phoneTBLMDL;

    private ContactManager contactManager;
    private Contacts contactsFrame;
    private GroupManager groupManager;

    private Map<Group, JCheckBox> groupCheckBoxes = new HashMap<>();
    private JCheckBox noGroupsCheckBox;
    private JPanel groupPanel;

    public AddContacts(ContactManager contactManager, Contacts contactsFrame, GroupManager groupManager) {
        this.contactManager = contactManager;
        this.groupManager = groupManager;
        this.contactsFrame = contactsFrame;

        // Register this frame as an observer
        this.groupManager.addObserver(this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 750);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel gestionLBL = new JLabel("Gestion des Contacts");
        gestionLBL.setForeground(new Color(0, 128, 255));
        gestionLBL.setFont(new Font("Tahoma", Font.PLAIN, 35));
        gestionLBL.setBounds(245, 22, 357, 43);
        contentPane.add(gestionLBL);

        JLabel newContactLBL = new JLabel("New Contact");
        newContactLBL.setFont(new Font("Tahoma", Font.PLAIN, 30));
        newContactLBL.setForeground(Color.RED);
        newContactLBL.setBounds(10, 105, 173, 50);
        contentPane.add(newContactLBL);

        JLabel firstNameLBL = new JLabel("First Name");
        firstNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        firstNameLBL.setBounds(322, 92, 96, 25);
        contentPane.add(firstNameLBL);

        firstNameTXF = new JTextField();
        firstNameTXF.setBounds(428, 98, 245, 20);
        contentPane.add(firstNameTXF);

        JLabel lastNameLBL = new JLabel("Last Name");
        lastNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        lastNameLBL.setBounds(322, 123, 96, 23);
        contentPane.add(lastNameLBL);

        lastNameTXF = new JTextField();
        lastNameTXF.setBounds(428, 128, 245, 20);
        contentPane.add(lastNameTXF);

        JLabel cityLBL = new JLabel("City");
        cityLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        cityLBL.setBounds(322, 157, 46, 25);
        contentPane.add(cityLBL);

        cityTXF = new JTextField();
        cityTXF.setBounds(376, 163, 297, 20);
        contentPane.add(cityTXF);

        JLabel phoneLBL = new JLabel("Phone Numbers");
        phoneLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        phoneLBL.setBounds(474, 194, 145, 14);
        contentPane.add(phoneLBL);

        Object[] columnNames = {"Region Code", "Phone Number"};
        phoneTBLMDL = new DefaultTableModel(columnNames, 7);
        phoneTBL = new JTable(phoneTBLMDL);
        JScrollPane scrollPane = new JScrollPane(phoneTBL);
        scrollPane.setBounds(388, 230, 285, 157);
        contentPane.add(scrollPane);

        JLabel modifyGroupLBL = new JLabel("Modify Contact Groups");
        modifyGroupLBL.setFont(new Font("Tahoma", Font.PLAIN, 15));
        modifyGroupLBL.setBounds(458, 400, 161, 14);
        contentPane.add(modifyGroupLBL);

        groupPanel = new JPanel();
        groupPanel.setLayout(null);
        groupPanel.setBounds(430, 420, 250, 200);
        contentPane.add(groupPanel);

        noGroupsCheckBox = new JCheckBox("No Groups");
        noGroupsCheckBox.setBounds(0, 0, 150, 25);
        groupPanel.add(noGroupsCheckBox);
        noGroupsCheckBox.setSelected(true);

        noGroupsCheckBox.addActionListener(e -> {
            if (noGroupsCheckBox.isSelected()) {
                groupCheckBoxes.values().forEach(cb -> cb.setSelected(false));
            }
        });

        JButton saveBTN = new JButton("Save");
        saveBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        saveBTN.setBounds(419, 677, 89, 23);
        contentPane.add(saveBTN);

        JButton cancelBTN = new JButton("Cancel");
        cancelBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        cancelBTN.setBounds(584, 677, 89, 23);
        contentPane.add(cancelBTN);

        saveBTN.addActionListener(this::saveContact);
        cancelBTN.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(null, "Vous voulez quitter cette fenetre?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        refreshGroupsUI();
    }

    private void refreshGroupsUI() {
        groupCheckBoxes.clear();
        groupPanel.removeAll();

        int yOffset = 0;

        for (Group group : groupManager.getGroupSET()) {
            JCheckBox cb = new JCheckBox(group.getName());
            cb.setBounds(0, yOffset, 150, 25);
            groupCheckBoxes.put(group, cb);
            groupPanel.add(cb);
            yOffset += 30;

            cb.addActionListener(e -> {
                boolean anySelected = groupCheckBoxes.values().stream().anyMatch(JCheckBox::isSelected);
                noGroupsCheckBox.setSelected(!anySelected);
            });
        }

        noGroupsCheckBox.setBounds(0, yOffset, 150, 25);
        groupPanel.add(noGroupsCheckBox);

        groupPanel.revalidate();
        groupPanel.repaint();
    }

    private void saveContact(ActionEvent e) {
        String firstName = firstNameTXF.getText().trim();
        String lastName = lastNameTXF.getText().trim();
        String city = cityTXF.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || city.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Un contact doit avoir un nom, un prenom, une ville et un numero de telephone", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Contact contact = new Contact(firstName, lastName, city);

        for (int i = 0; i < phoneTBLMDL.getRowCount(); i++) {
            Object region = phoneTBLMDL.getValueAt(i, 0);
            Object number = phoneTBLMDL.getValueAt(i, 1);

            if (region != null && number != null) {
                String regionStr = region.toString().trim();
                String numberStr = number.toString().trim();

                if (!regionStr.matches("\\d{2}") || !numberStr.matches("\\d{6}")) {
                    JOptionPane.showMessageDialog(this, "Invalid phone format (XX-XXXXXX)", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                contact.addPhoneNumber(regionStr, numberStr);
            }
        }

        if (contact.getPhoneNumberSET().isEmpty()) {
            JOptionPane.showMessageDialog(this, "At least one phone number is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        contactManager.addContact(contact);  // This will trigger notifyObservers()

        boolean addedToGroup = false;

        for (Map.Entry<Group, JCheckBox> entry : groupCheckBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                entry.getKey().addContact(contact);
                addedToGroup = true;
            }
        }

        if (!addedToGroup) {
            for (Group group : groupManager.getGroupSET()) {
                if (group.getName().equalsIgnoreCase("No Groups")) {
                    group.addContact(contact);
                    break;
                }
            }
        }

        contactManager.sortByFirstName();
        contactsFrame.refreshContactLST(contactManager.getContacts());

        groupManager.triggerUpdate();  // Optional: if groups need to be refreshed

        dispose();
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::refreshGroupsUI);
    }
}
