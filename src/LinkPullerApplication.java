import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.net.*; // from linkPuller
import java.io.*; // from linkPuller


public class LinkPullerApplication implements ActionListener {
    private JFrame mainFrame;
    private JLabel statusLabel;
    private JPanel controlPanel;
    private JMenuBar mb;
    private JMenu file, edit, help;
    private JMenuItem cut, copy, paste, selectAll;
    private JTextArea outputArea; //typing area
    private JTextArea urlinputArea;
    private JTextArea filterArea;
    private int screenWIDTH=800;
    private int screenHEIGHT=700;


    public LinkPullerApplication() {
        prepareGUI();
    }

    public static void main(String[] args) {
        LinkPullerApplication linkPullerApp = new LinkPullerApplication();
        linkPullerApp.showLinkPuller();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Link Puller Application");
        mainFrame.setSize(screenWIDTH, screenHEIGHT);
        mainFrame.setLayout(new BorderLayout());// makes boxes in the lid that are the same dimensions

        //menu at top
        cut = new JMenuItem("cut");
        copy = new JMenuItem("copy");
        paste = new JMenuItem("paste");
        selectAll = new JMenuItem("selectAll");
        cut.addActionListener(this);
        copy.addActionListener(this);
        paste.addActionListener(this);
        selectAll.addActionListener(this);

        mb = new JMenuBar();
        file = new JMenu("File");
        edit = new JMenu("Edit");
        help = new JMenu("Help");
        edit.add(cut);
        edit.add(copy);
        edit.add(paste);
        edit.add(selectAll);
        mb.add(file);
        mb.add(edit);
        mb.add(help);
        //end menu at top

        outputArea = new JTextArea(); // ta = area can be typed in. j button. At a button = j button
        outputArea.setEditable(false);
        outputArea.setBounds(50, 5, screenWIDTH-100, screenHEIGHT-50);
        outputArea.setBackground(Color.lightGray); // spicy extension
        outputArea.setFont(new Font("Times New Roman", Font.BOLD, 18)); // research on google
        //mainFrame.add(mb);  //add menu bar
        // mainFrame.add(ta);//add typing area
        // mainFrame.setJMenuBar(mb); //set menu bar

        statusLabel = new JLabel("", JLabel.CENTER); //
        statusLabel.setSize(350, 100);

        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                System.exit(0);
            }
        });
        controlPanel = new JPanel(); // being used for
        controlPanel.setLayout(new FlowLayout()); //set the layout of the pannel
        // three types of layouts: grid, boarder layout
        // mainFrame.add(controlPanel);
        // mainFrame.add(statusLabel);
        mainFrame.setVisible(true); // make sure its true
    }

    private void showLinkPuller() {

        JButton submitButton = new JButton("Submit");
        JButton resetButton = new JButton("Reset");
        JButton Uppercase = new JButton("Uppercase");
        //  JButton Button4 = new JButton("Button 4");
        JButton Button5 = new JButton("Button 5");

        urlinputArea = new JTextArea(1,20);
        filterArea = new JTextArea(1,15);
        controlPanel.add(new JLabel("Website URL:")); // researched jlabel on google
        controlPanel.add(urlinputArea);

        controlPanel.add(new JLabel("Filter:")); // researched Jlabel on google
        controlPanel.add(filterArea);
        controlPanel.add(submitButton);
        controlPanel.add(resetButton);
        controlPanel.add(Uppercase);

        submitButton.setActionCommand("Submit");
        resetButton.setActionCommand("Reset");
        Uppercase.setActionCommand("Uppercase");
        //  Button3.setActionCommand("Button 3");

        submitButton.addActionListener(new LinkButtonListener());
        resetButton.addActionListener(new LinkButtonListener());
        Uppercase.addActionListener(new LinkButtonListener());
        // Button4.addActionListener(new LinkButtonListener());
        Button5.addActionListener(new LinkButtonListener());


        mainFrame.add(controlPanel, BorderLayout.NORTH);

        //  mainFrame.add(Button3, BorderLayout.SOUTH);
        //  mainFrame.add(Button4, BorderLayout.WEST);

        JScrollPane scrollPane = new JScrollPane(outputArea); // found this on youtube looking for ways to do scroll
        // scrolls side to side when you add a lot of text
        mainFrame.add(scrollPane, BorderLayout.CENTER);
        // mainFrame.add(Uppercase);

        mainFrame.setVisible(true);

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cut)
            outputArea.cut();
        if (e.getSource() == paste)
            outputArea.paste();
        if (e.getSource() == copy)
            outputArea.copy();
        if (e.getSource() == selectAll)
            outputArea.selectAll();
    }

    private class LinkButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();

            if (command.equals("Submit")) {
                outputArea.setText("");
                try {
                    int totalLinks = 0;
                    int matchingLinks = 0;
                    String website = urlinputArea.getText();
                    String filter = filterArea.getText();
                    URL websiteURL = new URL(website); // insert url. converts users website address into a url
                    URLConnection websiteConnection = websiteURL.openConnection();
                    websiteConnection.setRequestProperty("User-Agent", "Mozilla 5.0 (Windows; U; " + "Windows NT 5.1; en-US; rv:1.8.0.11) ");
                    BufferedReader HTMLreader = new BufferedReader(
                            new InputStreamReader(websiteConnection.getInputStream()));
                    String htmlLine;
                    while ((htmlLine = HTMLreader.readLine()) != null) {
                        String originalLine = htmlLine;

                        // old code from link puller
                        while (htmlLine.contains("href=\"")) { // finds links that use double qoutes
                            int linkStart = htmlLine.indexOf("href=\"") + 6; // skips first 6 of href and quotes to find where url begins
                            int linkEnd = htmlLine.indexOf("\"", linkStart); // finds the closing double qoute where the link ends

                            if (linkEnd > linkStart) { // checks that a valid ending position was found
                                String link = htmlLine.substring(linkStart, linkEnd); // extracts url from html line
                                totalLinks++;

                                if (link.contains(filter)) {
                                    matchingLinks++;
                                    outputArea.append(link + "\n");
                                }
                                htmlLine = htmlLine.substring(linkEnd + 1); // searches for more links on the same line
                            } else {
                                break;
                            }
                        }
                        htmlLine = originalLine;
                        while (htmlLine.contains("href='")) { // finds links that have single qoutes
                            int linkStart = htmlLine.indexOf("href='") + 6; // skips past 6 characters of href to start at the link
                            int linkEnd = htmlLine.indexOf("'", linkStart); // end of the link

                            if (linkEnd > linkStart) { // link end > start
                                String link = htmlLine.substring(linkStart, linkEnd); // extracts link
                                if (link.contains(filter)) {
                                    outputArea.append(link + "\n");
                                }
                                htmlLine = htmlLine.substring(linkEnd + 1); // searches for more links on the same line
                            } else {
                                break;
                            }
                        }
                    }
                    HTMLreader.close();
                    if (totalLinks == 0) {
                        outputArea.setText("No links were found");
                    } else if (matchingLinks == 0) {
                        outputArea.setText("Links were found but does not have your filter word");
                    }

                } catch (Exception ex) {
                    outputArea.setText("Unable to access the website; Check the url is available");
                    System.out.println(ex);
                }


            } else if (command.equals("Reset")) {
                urlinputArea.setText("");
                outputArea.setText("");
                filterArea.setText("");
            } else if (command.equals("Uppercase")) {
                outputArea.setText(urlinputArea.getText().toUpperCase());
            } else {
                statusLabel.setText("Cancel Button clicked.");
            }
// testt

        }
    }
}



