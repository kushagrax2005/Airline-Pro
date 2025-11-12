JLabel logo = new JLabel();
            logo.setBounds(30, 30, 180, 180);
            try {
                ImageIcon icon = new ImageIcon("logo.png"); // optional: provide logo.png
                Image img = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
                logo.setIcon(new ImageIcon(img));
            } catch (Exception ignored) {}
            add(logo);