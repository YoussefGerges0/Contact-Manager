import model.Contact;
import model.ContactManager;
import model.Group;
import model.GroupManager;
import model.PhoneNumber;
import model.MyObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.*;

public class ContactsUpdate extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTextField firstNameTXF;
    private JTextField lastNameTXF;
    private JTextField cityTXF;
    private JTable phoneTBL;

    private ContactManager contactManager;
    private Contact selectedContact;
    private Contacts parentFrame;
    private GroupManager groupManager;
    private ContactsView contactsView; // For refreshing view on update

    private Map<Group, JCheckBox> groupCheckBoxes = new HashMap<>();
    private JCheckBox noGroupsCheckBox;

    public ContactsUpdate(ContactManager contactManager, GroupManager groupManager, Contacts parentFrame, Contact selectedContact, ContactsView contactsView) {
        this.contactManager = contactManager;
        this.groupManager = groupManager;
        this.parentFrame = parentFrame;
        this.selectedContact = selectedContact;
        this.contactsView = contactsView;

        groupManager.addObserver(this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 750);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                groupManager.removeObserver(ContactsUpdate.this);
            }
        });

        JLabel titleLBL = new JLabel("Update Contact");
        titleLBL.setFont(new Font("Tahoma", Font.PLAIN, 30));
        titleLBL.setForeground(Color.RED);
        titleLBL.setBounds(10, 105, 300, 50);
        contentPane.add(titleLBL);

        JLabel gestionLBL = new JLabel("Gestion des Contacts");
        gestionLBL.setForeground(new Color(0, 128, 255));
        gestionLBL.setFont(new Font("Tahoma", Font.PLAIN, 35));
        gestionLBL.setBounds(245, 22, 357, 43);
        contentPane.add(gestionLBL);

        JLabel firstNameLBL = new JLabel("First Name");
        firstNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        firstNameLBL.setBounds(322, 92, 96, 25);
        contentPane.add(firstNameLBL);

        JLabel lastNameLBL = new JLabel("Last Name");
        lastNameLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        lastNameLBL.setBounds(322, 123, 96, 23);
        contentPane.add(lastNameLBL);

        firstNameTXF = new JTextField(selectedContact.getFirstName());
        firstNameTXF.setBounds(428, 98, 245, 20);
        contentPane.add(firstNameTXF);

        lastNameTXF = new JTextField(selectedContact.getLastName());
        lastNameTXF.setBounds(428, 128, 245, 20);
        contentPane.add(lastNameTXF);

        JLabel cityLBL = new JLabel("City");
        cityLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        cityLBL.setBounds(322, 157, 46, 25);
        contentPane.add(cityLBL);

        cityTXF = new JTextField(selectedContact.getCity());
        cityTXF.setBounds(376, 163, 297, 20);
        contentPane.add(cityTXF);

        JLabel phoneLBL = new JLabel("Phone Numbers");
        phoneLBL.setFont(new Font("Tahoma", Font.PLAIN, 20));
        phoneLBL.setBounds(474, 194, 145, 14);
        contentPane.add(phoneLBL);

        Object[] columnNames = {"Region Code", "Phone Number"};
        DefaultTableModel phoneTBLMDL = new DefaultTableModel(columnNames, 7);
        phoneTBL = new JTable(phoneTBLMDL);
        JScrollPane scrollPane = new JScrollPane(phoneTBL);
        scrollPane.setBounds(388, 230, 285, 157);
        contentPane.add(scrollPane);

        int row = 0;
        for (PhoneNumber phone : selectedContact.getPhoneNumberSET()) {
            if (row >= phoneTBLMDL.getRowCount()) {
                phoneTBLMDL.addRow(new Object[]{null, null});
            }
            phoneTBLMDL.setValueAt(phone.getNumber(), row, 0);
            phoneTBLMDL.setValueAt(phone.getType(), row, 1);
            row++;
        }

        JLabel modifyGroupLBL = new JLabel("Modify Contact Groups");
        modifyGroupLBL.setFont(new Font("Tahoma", Font.PLAIN, 15));
        modifyGroupLBL.setBounds(458, 400, 200, 14);
        contentPane.add(modifyGroupLBL);

        buildGroupCheckboxes();

        JButton saveBTN = new JButton("Save");
        saveBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        saveBTN.setBounds(419, 677, 89, 23);
        contentPane.add(saveBTN);

        JButton cancelBTN = new JButton("Cancel");
        cancelBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        cancelBTN.setBounds(584, 677, 89, 23);
        contentPane.add(cancelBTN);

        saveBTN.addActionListener((ActionEvent e) -> {
            String firstName = firstNameTXF.getText().trim();
            String lastName = lastNameTXF.getText().trim();
            String city = cityTXF.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || city.isEmpty()) {
                JOptionPane.showMessageDialog(null, "All fields are required.");
                return;
            }

            Contact updatedContact = new Contact(firstName, lastName, city);
            Set<String> seenNumbers = new HashSet<>();

            for (int i = 0; i < phoneTBL.getRowCount(); i++) {
                Object region = phoneTBL.getValueAt(i, 0);
                Object number = phoneTBL.getValueAt(i, 1);

                if ((region == null || region.toString().trim().isEmpty()) &&
                    (number == null || number.toString().trim().isEmpty())) {
                    continue;
                }

                String regionStr = (region != null) ? region.toString().trim() : "";
                String numberStr = (number != null) ? number.toString().trim() : "";

                if (!regionStr.matches("\\d{2}")) {
                    JOptionPane.showMessageDialog(null, "Region code must be exactly 2 digits.",
                            "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!numberStr.matches("\\d{6}")) {
                    JOptionPane.showMessageDialog(null, "Phone number must be exactly 6 digits.",
                            "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String fullNumber = regionStr + numberStr;
                if (seenNumbers.contains(fullNumber)) {
                    JOptionPane.showMessageDialog(null, "A contact cannot have duplicate phone numbers.",
                            "Error Message", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                seenNumbers.add(fullNumber);
                updatedContact.addPhoneNumber(regionStr, numberStr);
            }

            if (updatedContact.getPhoneNumberSET().isEmpty()) {
                JOptionPane.showMessageDialog(null, "At least one phone number is required.");
                return;
            }

            // Remove from all groups first
            for (Group group : groupManager.getGroupSET()) {
                group.removeContact(selectedContact);
            }

            boolean addedToGroup = false;

            if (noGroupsCheckBox.isSelected()) {
                for (Group group : groupManager.getGroupSET()) {
                    if (group.getName().equalsIgnoreCase("No Groups")) {
                        group.addContact(updatedContact);
                        addedToGroup = true;
                        break;
                    }
                }
            } else {
                for (Map.Entry<Group, JCheckBox> entry : groupCheckBoxes.entrySet()) {
                    if (entry.getValue().isSelected()) {
                        entry.getKey().addContact(updatedContact);
                        addedToGroup = true;
                    }
                }
            }

            if (!addedToGroup) {
                for (Group group : groupManager.getGroupSET()) {
                    if (group.getName().equalsIgnoreCase("No Groups")) {
                        group.addContact(updatedContact);
                        break;
                    }
                }
            }

            contactManager.updateContact(selectedContact, updatedContact);

            // Refresh the open ContactsView if available
            if (contactsView != null) {
                contactsView.refreshContact(updatedContact);
            }

            if (parentFrame != null) {
                parentFrame.refreshContactLST(contactManager.getContacts());
            }

            groupManager.writeGroups();

            dispose();
        });

        cancelBTN.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(null, "Discard changes?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
            }
        });
    }

    private void buildGroupCheckboxes() {
        for (JCheckBox cb : groupCheckBoxes.values()) contentPane.remove(cb);
        if (noGroupsCheckBox != null) contentPane.remove(noGroupsCheckBox);
        groupCheckBoxes.clear();

        int yOffset = 430;
        for (Group group : groupManager.getGroupSET()) {
            boolean isMember = group.getContacts().contains(selectedContact);
            JCheckBox groupCHK = new JCheckBox(group.getName(), isMember);
            groupCHK.setBounds(450, yOffset, 150, 25);
            contentPane.add(groupCHK);
            groupCheckBoxes.put(group, groupCHK);
            yOffset += 30;
        }

        noGroupsCheckBox = new JCheckBox("No Groups");
        noGroupsCheckBox.setBounds(450, yOffset, 150, 25);
        contentPane.add(noGroupsCheckBox);

        boolean inAnyGroup = groupCheckBoxes.keySet().stream()
                .anyMatch(g -> g.getContacts().contains(selectedContact));
        noGroupsCheckBox.setSelected(!inAnyGroup);

        for (JCheckBox cb : groupCheckBoxes.values()) {
            cb.addActionListener(e -> {
                boolean anySelected = groupCheckBoxes.values().stream().anyMatch(JCheckBox::isSelected);
                noGroupsCheckBox.setSelected(!anySelected);
            });
        }

        noGroupsCheckBox.addActionListener(e -> {
            if (noGroupsCheckBox.isSelected()) {
                groupCheckBoxes.values().forEach(cb -> cb.setSelected(false));
            }
        });

        contentPane.repaint();
        contentPane.revalidate();
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(this::buildGroupCheckboxes);
    }
}
