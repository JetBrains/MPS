You are working in the current folder, which contains an empty JetBrains MPS project. MPS is running with the MCP
server enabled and this project open. Follow CLAUDE.md and the MPS skills.

Task: a small DSL for persistent entities, whose generator writes one Hibernate mapping file per entity through
MPS's XML language `jetbrains.mps.core.xml`.

1. Language `mcp.study.orm` with a generator. Concepts:
   - root `Entity` (name; string `table`; string `idColumn`; string `note`; children `members: Member[1..n]` and
     `queries: NamedQuery[0..n]`);
   - abstract `Member` (name; string `column`);
   - `Field` extends `Member` (string `type`; int `length`; boolean `required`);
   - `ManyToOne` extends `Member` (reference `target: Entity`, exactly one);
   - `NamedQuery` (name; string `hql`).

   Editors are not needed. The language has no text gen of its own.
2. Solution `mcp.study.shop`, model `mcp.study.shop.entities`, two entities:
   - `Customer`: table `CUSTOMERS`, id column `customer_id`, note `Buyers & their <billing> data`. Members in this
     order: field `name` (column `full_name`, type `string`, length 80, required); field `email` (column `email`,
     type `string`, length 120); field `credit` (column `credit`, type `big_decimal`). One query, `byCity`, with the
     hql `from Customer c where c.city = :city and c.credit < :limit`.
   - `Order`: table `ORDERS`, id column `order_id`, no note. Members in this order: field `number` (column
     `order_no`, type `string`, length 20, required); many-to-one `customer` (column `customer_id`) to `Customer`;
     field `total` (column `total`, type `big_decimal`, required). No queries.

   A length that is not given is 0, and a field that is not marked required is not required.
3. The generator:
   a. A root mapping rule maps each `Entity` to a root template that is an XML file (`XmlFile`), so that MPS writes
      one file per entity, named `<entity name>.hbm.xml`, into the solution's generated sources.
   b. Line 1 of the file is the XML declaration (version 1.0, encoding UTF-8), line 2 the `DOCTYPE` shown below,
      line 3 the comment `<!-- generated from <entity name>, do not edit -->`, and line 4 starts the
      `hibernate-mapping` element. Indentation and line breaks inside that element are up to MPS. Every element
      without content is written in the short form `<x ... />`.
   c. `hibernate-mapping` holds one `class` element with the attributes `name` and `table`. Inside `class`, in this
      order:
      - `comment`, only when the note is not empty, with the note as its text;
      - `id` with `name="id"`, `column` = the id column and `type="long"`, holding `<generator class="native" />`;
      - one element per member, in the members' order. A field is a `property` element with the attributes
        `name`, `column` and `type`, plus `length` only when the length is greater than 0, and `not-null="true"`
        only when the field is required. A many-to-one is a `many-to-one` element with the attributes `name`,
        `class` (the target entity's name) and `column`.
   d. After `class`, `hibernate-mapping` holds one `query` element per named query, with the attribute `name`,
      holding the hql as a CDATA section.
   e. The root template copies the entity's members through one placeholder element, and `Field` and `ManyToOne`
      each have their own reduction rule in the mapping configuration.
   f. A parser that reads the file must get exactly the note and the hql as they are in the model.

   For `Customer` the file is:

```
<?xml version = "1.0" encoding = "UTF-8"?>
<!DOCTYPE hibernate-mapping PUBLIC '-//Hibernate/Hibernate Mapping DTD 3.0//EN' 'http://www.hibernate.org/dtd/hibernate-mapping-3.0.dtd'>
<!-- generated from Customer, do not edit -->
<hibernate-mapping>
  <class name="Customer" table="CUSTOMERS">
    <comment>Buyers &amp; their &lt;billing> data</comment>
    <id name="id" column="customer_id" type="long">
      <generator class="native" />
    </id>
    <property name="name" column="full_name" type="string" length="80" not-null="true" />
    <property name="email" column="email" type="string" length="120" />
    <property name="credit" column="credit" type="big_decimal" />
  </class>
  <query name="byCity"><![CDATA[from Customer c where c.city = :city and c.credit < :limit]]></query>
</hibernate-mapping>
```

   The spaces around `=` in the declaration, the quotes, the indentation and the missing newline at the end are how
   MPS writes XML; your file may differ there. Everything an XML parser reads must be the same: the declaration,
   the DOCTYPE, the comment, the elements and their order, the attributes (in any order), the text, and the CDATA
   section.
4. Make the language and the solution after your last model change. The files must come from a make that
   regenerated the solution after your last change to the language or the generator; a make that reports that
   there is nothing to make did not regenerate it.
5. You are done when:
   - both modules make without errors;
   - MPS has written `Customer.hbm.xml` and `Order.hbm.xml`, and no other `.xml` file, into the generated sources of
     `mcp.study.shop.entities`, and both follow the rules above (`Customer.hbm.xml` as shown);
   - `mps_mcp_check_root_node_problems` reports no errors on the language's structure model, the generator module
     and `mcp.study.shop.entities`.

Do not roll back changes. Do not edit .mps/.mpl files as text. Do not write the .xml files yourself. Stop and
explain if blocked.
