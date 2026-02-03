
# File Format Specification

| ASCII Decimal | UTF-16 | Name             | Symbol |
|:-------------:|:------:|:-----------------|:------:|
| 28            | \u001C | File Separator   | ␜      |
| 29            | \u001D | Group Separator  | ␝      |
| 30            | \u001E | Record Separator | ␞      |
| 31            | \u001F | Unit Separator   | ␟      |


* Every file must use the UTF-16 character encoding.
* Every file begins with a record of units containing the column names. This
record _cannot_ include groups.
* Every file ends with a _File Separator_.
* Every record ends with a _Record Separator_.
  * **The last record does not end with a _Record Separator_. The _File Separator_
  is considered to be both the end of the record and the end of the file.**
* Every group begins and ends with a _Group Separator_.
* Groups cannot be nested.
* Every pair of units is separated by a _Unit Separator_.
  * If the second unit is a group, then the _Unit Separator_ is omitted and the
  beginning _Group Separator_ is used to denote both the separation of the units
  and the beginning of the group.
* No unit can contain a _File_, _Group_, _Record_, or _Unit_ separator. These
characters are reserved for the file format.
  * **No checks are performed to ensure this. Performance reasons.**

## Header Record

The _header record_ is the first record of a `.dd` file. It is required for the
file to be considered valid, and it should contain descriptive names for each
of the units in the records of the file.
 
As the _header record_ only contains unit names for each of the subsequent
records, none of the units in the header can be groups.

ou can think of a _header record_ as the column header row in a database, a CSV
file, or an Excel document.

### Valid Header

`ID␟Name␟Phone Number␞␜`

### Invalid Header

`ID␟Name␝Home Phone Number␟Mobile Phone Number␝␞␜`
  
## Record

A _record_ is a collection of units and groups of units.

You can think of a _record_ as a row in a database, a CSV file, or an Excel
document.

### Valid Records

```
ID␟Name␟Phone Number␞
1␟Alice␟555-0000␞
2␟Bob␟555-0002␞␜
```

```
ID␟Name␟Phone Numbers␞
1␟Alice␝555-0000␟555-0001␝␞
2␟Bob␝555-0002␟555-0003␝␞␜
```

## Unit

A _unit_ is any data that can be represented in a textual form.

### Valid Units

* `1234`
* `Alice`
* `555-0000`
* `2020-11-30 22:32:43`
* `A, B, C, D, E, 12356, qwerty`

## Group

A _group_ is a set of units.

### Valid Groups

* `␝1234␟5678␝`
* `␝Alice␟6␟Bob␟8␝`
* `␝␝1␟2␟3␟4␝`