-- The shop wants a short description for each item. The column allows NULL because old items have no description yet.
ALTER TABLE menu_items ADD COLUMN description TEXT;
