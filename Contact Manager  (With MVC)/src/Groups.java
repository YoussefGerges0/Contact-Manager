import model.Group;
import model.Contact;
import model.ContactManager;
import model.GroupManager;
import model.MyObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Iterator;

public class Groups extends JFrame implements MyObserver {

    private JPanel contentPane;
    private JTable GroupTBL;
    private JTable GroupInfoTBL;
    private DefaultTableModel GroupTBLMDL;
    private DefaultTableModel GroupInfoTBLMDL;
    private GroupManager groupManager;
    private ContactManager contactManager;
    private Group selectedGroup = null;

    // Track currently open ContactsView to update or dispose as needed
    private ContactsView openView = null;

    public Groups(ContactManager contactManager, GroupManager groupManager) {
        this.contactManager = contactManager;
        this.groupManager = groupManager;
        this.groupManager.addObserver(this);
        this.contactManager.addObserver(this);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 800, 600);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblTitle = new JLabel("Groups");
        lblTitle.setForeground(Color.RED);
        lblTitle.setFont(new Font("Tahoma", Font.PLAIN, 30));
        lblTitle.setBounds(10, 133, 118, 37);
        contentPane.add(lblTitle);

        JPanel panel = new JPanel();
        panel.setBackground(Color.CYAN);
        panel.setBounds(154, 64, 280, 486);
        contentPane.add(panel);

        JLabel lblHeader = new JLabel("Gestion Des Contacts");
        lblHeader.setForeground(Color.BLUE);
        lblHeader.setFont(new Font("Tahoma", Font.PLAIN, 38));
        lblHeader.setBounds(232, 11, 412, 42);
        contentPane.add(lblHeader);

        JLabel lblGroups = new JLabel("List of groups");
        lblGroups.setFont(new Font("Tahoma", Font.PLAIN, 20));
        lblGroups.setBounds(512, 81, 132, 37);
        contentPane.add(lblGroups);

        GroupTBLMDL = new DefaultTableModel(new Object[]{"Group name", "Nb. of contacts"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        GroupTBL = new JTable(GroupTBLMDL);
        JScrollPane GroupSCP = new JScrollPane(GroupTBL);
        GroupSCP.setBounds(470, 145, 250, 157);
        contentPane.add(GroupSCP);

        GroupInfoTBLMDL = new DefaultTableModel(new Object[]{"Contact Name", "Contact City"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        GroupInfoTBL = new JTable(GroupInfoTBLMDL);
        JScrollPane GroupInfoSCP = new JScrollPane(GroupInfoTBL);
        GroupInfoSCP.setBounds(470, 344, 250, 157);
        contentPane.add(GroupInfoSCP);

        JButton UpdateBTN = new JButton("Update Group");
        UpdateBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        UpdateBTN.setBounds(470, 527, 132, 23);
        contentPane.add(UpdateBTN);

        JButton DeleteBTN = new JButton("Delete");
        DeleteBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        DeleteBTN.setBounds(625, 527, 89, 23);
        contentPane.add(DeleteBTN);

        JButton AddGroupBTN = new JButton("Add Group");
        AddGroupBTN.setFont(new Font("Tahoma", Font.PLAIN, 15));
        AddGroupBTN.setBounds(10, 220, 118, 23);
        contentPane.add(AddGroupBTN);

        AddGroupBTN.addActionListener(e -> {
            AddGroups addGroupsFrame = new AddGroups(contactManager, groupManager, this);
            addGroupsFrame.setVisible(true);
        });

        DeleteBTN.addActionListener(e -> {
            int selectedIndex = GroupTBL.getSelectedRow();
            if (selectedIndex >= 0 && selectedIndex < groupManager.getGroupSET().size()) {
                Iterator<Group> it = groupManager.getGroupSET().iterator();
                int i = 0;
                while (it.hasNext()) {
                    Group group = it.next();
                    if (i == selectedIndex) {
                        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this group?", "Confirm", JOptionPane.YES_NO_OPTION);
                        if (confirm == JOptionPane.YES_OPTION) {
                            groupManager.removeGroup(group); // This triggers update()
                            GroupInfoTBLMDL.setRowCount(0);
                            // If open ContactsView is related, close it:
                            if (openView != null) {
                                groupManager.removeObserver(openView);
                                openView.dispose();
                                openView = null;
                            }
                        }
                        break;
                    }
                    i++;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a group to delete.");
            }
        });

        UpdateBTN.addActionListener(e -> {
            int selectedIndex = GroupTBL.getSelectedRow();
            if (selectedIndex >= 0 && selectedIndex < groupManager.getGroupSET().size()) {
                Iterator<Group> it = groupManager.getGroupSET().iterator();
                int i = 0;
                while (it.hasNext()) {
                    Group group = it.next();
                    if (i == selectedIndex) {
                        GroupsUpdate updateFrame = new GroupsUpdate(contactManager, groupManager, group);
                        updateFrame.setVisible(true);
                        break;
                    }
                    i++;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a group to update.");
            }
        });

        GroupTBL.getSelectionModel().addListSelectionListener(e -> {
            int selectedIndex = GroupTBL.getSelectedRow();
            if (selectedIndex >= 0 && selectedIndex < groupManager.getGroupSET().size()) {
                Iterator<Group> it = groupManager.getGroupSET().iterator();
                int i = 0;
                while (it.hasNext()) {
                    Group g = it.next();
                    if (i == selectedIndex) {
                        refreshGroupInfoTable(g);
                        break;
                    }
                    i++;
                }
            }
        });

        GroupInfoTBL.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && selectedGroup != null) {
                int selectedIndex = GroupInfoTBL.getSelectedRow();
                java.util.List<Contact> contactList = new java.util.ArrayList<>(selectedGroup.getContacts());
                if (selectedIndex >= 0 && selectedIndex < contactList.size()) {
                    Contact selectedContact = contactList.get(selectedIndex);

                    // Close any existing open view before opening a new one
                    if (openView != null) {
                        groupManager.removeObserver(openView);
                        openView.dispose();
                    }

                    openView = new ContactsView(selectedContact, groupManager);
                    openView.setVisible(true);

                    // Register view as observer for updates
                    groupManager.addObserver(openView);
                    contactManager.addObserver(openView);
                }
            }
        });

        loadGroupsFromManager(); // Initial load
    }

    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            groupsUpdated();

            if (selectedGroup != null) {
                // Refresh the selectedGroup with fresh data from groupManager
                Group freshGroup = getGroupByName(selectedGroup.getName());
                if (freshGroup != null) {
                    refreshGroupInfoTable(freshGroup);
                } else {
                    // Group was deleted or no longer exists
                    selectedGroup = null;
                    GroupInfoTBLMDL.setRowCount(0);
                }
            }

            if (openView != null) {
                openView.update();
            }
        });
    }

    private Group getGroupByName(String groupName) {
        for (Group g : groupManager.getGroupSET()) {
            if (g.getName().equals(groupName)) {
                return g;
            }
        }
        return null;
    }

    private void groupsUpdated() {
        loadGroupsFromManager();
        GroupInfoTBLMDL.setRowCount(0);
    }

    private void loadGroupsFromManager() {
        GroupTBLMDL.setRowCount(0);
        for (Group g : groupManager.getGroupSET()) {
            GroupTBLMDL.addRow(new Object[]{g.getName(), g.getContacts().size()});
        }
    }

    private void refreshGroupInfoTable(Group group) {
        selectedGroup = group;
        GroupInfoTBLMDL.setRowCount(0);
        for (Contact c : group.getContacts()) {
            String fullName = c.getFirstName() + " " + c.getLastName();
            GroupInfoTBLMDL.addRow(new Object[]{fullName, c.getCity()});
        }
    }

    @Override
    public void dispose() {
        if (openView != null) {
            groupManager.removeObserver(openView);
            contactManager.removeObserver(openView);
            openView.dispose();
            openView = null;
        }
        groupManager.removeObserver(this);
        contactManager.removeObserver(this);
        super.dispose();
    }
}
