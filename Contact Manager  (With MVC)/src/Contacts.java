import model.Contact;
import model.ContactManager;
import model.GroupManager;
import model.Group;
import model.MyObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.TreeSet;

public class Contacts extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTextField SearchTXF;
    private ContactManager ContactSET;
    private GroupManager groupManager;
    private JList<Contact> ContactLST;
    private DefaultListModel<Contact> ContactLSTMDL = new DefaultListModel<>();

    // Track the currently open ContactsView
    private ContactsView openContactsView;

    public Contacts(ContactManager ContactSET, GroupManager groupManager) {
        this.ContactSET = ContactSET;
        this.groupManager = groupManager;

        ContactSET.addObserver(this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 600);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel ContactsLBL = new JLabel("Contacts");
        ContactsLBL.setForeground(Color.RED);
        ContactsLBL.setFont(new Font("Tahoma", Font.PLAIN, 35));
        ContactsLBL.setBounds(10, 56, 136, 34);
        contentPane.add(ContactsLBL);

        JButton SortFNBTN = new JButton("Sort by First name");
        SortFNBTN.setBounds(18, 148, 160, 23);
        contentPane.add(SortFNBTN);

        JButton SortLNBTN = new JButton("Sort by Last name");
        SortLNBTN.setBounds(18, 208, 160, 23);
        contentPane.add(SortLNBTN);

        JButton SortCityBTN = new JButton("Sort by City");
        SortCityBTN.setBounds(18, 260, 160, 23);
        contentPane.add(SortCityBTN);

        JButton AddContactsBTN = new JButton("Add new Contacts");
        AddContactsBTN.setBounds(18, 315, 160, 23);
        contentPane.add(AddContactsBTN);

        JLabel SearchLBL = new JLabel("Search");
        SearchLBL.setFont(new Font("Tahoma", Font.PLAIN, 18));
        SearchLBL.setBounds(356, 76, 62, 23);
        contentPane.add(SearchLBL);

        JLabel GestionLBL = new JLabel("Gestion des Contacts");
        GestionLBL.setForeground(Color.BLUE);
        GestionLBL.setFont(new Font("Tahoma", Font.PLAIN, 38));
        GestionLBL.setBounds(226, 11, 372, 34);
        contentPane.add(GestionLBL);

        SearchTXF = new JTextField();
        SearchTXF.setBounds(439, 80, 238, 20);
        contentPane.add(SearchTXF);
        SearchTXF.setColumns(10);
        SearchTXF.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { searchContacts(); }
            public void removeUpdate(DocumentEvent e) { searchContacts(); }
            public void changedUpdate(DocumentEvent e) { searchContacts(); }
        });

        JPanel panel = new JPanel();
        panel.setBackground(Color.CYAN);
        panel.setBounds(213, 61, 62, 489);
        contentPane.add(panel);

        ContactLST = new JList<>(ContactLSTMDL);
        JScrollPane scrollPane = new JScrollPane(ContactLST, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBounds(427, 161, 250, 307);
        contentPane.add(scrollPane);

        JButton ViewBTN = new JButton("View");
        ViewBTN.setBounds(427, 527, 89, 23);
        contentPane.add(ViewBTN);
        ViewBTN.addActionListener(e -> {
            Contact selected = ContactLST.getSelectedValue();
            if (selected != null) {
                openContactsView = new ContactsView(selected, groupManager);
                openContactsView.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Choisissez un contact.");
            }
        });

        JButton UpdateBTN = new JButton("Update");
        UpdateBTN.setBounds(545, 527, 89, 23);
        contentPane.add(UpdateBTN);
        UpdateBTN.addActionListener(e -> {
            Contact selected = ContactLST.getSelectedValue();
            if (selected != null) {
                new ContactsUpdate(ContactSET, groupManager, this, selected, openContactsView).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Choisissez un contact.");
            }
        });

        JButton DeleteBTN = new JButton("Delete");
        DeleteBTN.setBounds(665, 527, 89, 23);
        contentPane.add(DeleteBTN);
        DeleteBTN.addActionListener(e -> {
            Contact selected = ContactLST.getSelectedValue();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this contact?", "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    // Remove contact from all groups before removing from contact manager
                    for (Group group : groupManager.getGroupSET()) {
                        if (group.getContacts().contains(selected)) {
                            group.removeContact(selected);
                        }
                    }

                    ContactSET.removeContact(selected);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a contact to delete.");
            }
        });

        AddContactsBTN.addActionListener(e -> new AddContacts(ContactSET, this, groupManager).setVisible(true));

        SortFNBTN.addActionListener(e -> refreshContactLST(ContactSET.sortByFirstName()));
        SortLNBTN.addActionListener(e -> refreshContactLST(ContactSET.sortByLastName()));
        SortCityBTN.addActionListener(e -> refreshContactLST(ContactSET.sortByCity()));

        // Initial load sorted by first name
        refreshContactLST(ContactSET.sortByFirstName());
    }

    private void searchContacts() {
        String keyword = SearchTXF.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            refreshContactLST(ContactSET.getContacts());
        } else {
            TreeSet<Contact> sortedResult = ContactSET.searchContactsTreeSet(keyword);
            refreshContactLST(sortedResult);
        }
    }

    public TreeSet<Contact> refreshContactLST(TreeSet<Contact> sortedSet) {
        ContactLSTMDL.clear();
        for (Contact contact : sortedSet) {
            ContactLSTMDL.addElement(contact);
        }
        return sortedSet;
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> refreshContactLST(ContactSET.getContacts()));
    }

    @Override
    public void dispose() {
        ContactSET.removeObserver(this);
        super.dispose();
    }
}
