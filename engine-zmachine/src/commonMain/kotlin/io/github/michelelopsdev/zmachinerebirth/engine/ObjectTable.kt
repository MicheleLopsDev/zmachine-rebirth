package io.github.michelelopsdev.zmachinerebirth.engine

// L'albero degli oggetti della versione 3 (Standard 1.1, §12): ogni oggetto ha 32 attributi,
// un genitore, un fratello, un primo figlio e una tabella di proprietà.
private const val DEFAULT_PROPERTIES_SIZE = 31 * 2
private const val OBJECT_ENTRY_SIZE = 9

class ObjectTable(private val memory: ByteArray, private val tableAddress: Int, private val abbreviations: Int) {

    private fun entryAddress(objectNumber: Int) =
        tableAddress + DEFAULT_PROPERTIES_SIZE + (objectNumber - 1) * OBJECT_ENTRY_SIZE

    // L'attributo 0 è il bit più alto del primo byte.
    fun hasAttribute(objectNumber: Int, attribute: Int): Boolean {
        val address = entryAddress(objectNumber) + attribute / 8
        val mask = 0x80 shr (attribute % 8)
        return (readByte(memory, address) and mask) != 0
    }

    fun setAttribute(objectNumber: Int, attribute: Int, value: Boolean) {
        val address = entryAddress(objectNumber) + attribute / 8
        val mask = 0x80 shr (attribute % 8)
        val current = readByte(memory, address)
        writeByte(memory, address, if (value) current or mask else current and mask.inv())
    }

    fun parent(objectNumber: Int) = readByte(memory, entryAddress(objectNumber) + 4)
    fun sibling(objectNumber: Int) = readByte(memory, entryAddress(objectNumber) + 5)
    fun child(objectNumber: Int) = readByte(memory, entryAddress(objectNumber) + 6)

    private fun setParent(objectNumber: Int, value: Int) = writeByte(memory, entryAddress(objectNumber) + 4, value)
    private fun setSibling(objectNumber: Int, value: Int) = writeByte(memory, entryAddress(objectNumber) + 5, value)
    private fun setChild(objectNumber: Int, value: Int) = writeByte(memory, entryAddress(objectNumber) + 6, value)

    fun remove(objectNumber: Int) {
        val parent = parent(objectNumber)
        if (parent == 0) return
        if (child(parent) == objectNumber) {
            setChild(parent, sibling(objectNumber))
        } else {
            var previous = child(parent)
            while (previous != 0 && sibling(previous) != objectNumber) {
                previous = sibling(previous)
            }
            if (previous != 0) setSibling(previous, sibling(objectNumber))
        }
        setParent(objectNumber, 0)
        setSibling(objectNumber, 0)
    }

    // L'oggetto diventa il primo figlio della destinazione.
    fun insert(objectNumber: Int, destination: Int) {
        remove(objectNumber)
        setSibling(objectNumber, child(destination))
        setChild(destination, objectNumber)
        setParent(objectNumber, destination)
    }

    private fun propertiesAddress(objectNumber: Int) = readWord(memory, entryAddress(objectNumber) + 7)

    // Il nome breve inizia subito dopo il byte con la sua lunghezza: è l'indirizzo usato dalle traduzioni.
    fun nameAddress(objectNumber: Int): Int = propertiesAddress(objectNumber) + 1

    fun name(objectNumber: Int): String {
        val address = propertiesAddress(objectNumber)
        if (readByte(memory, address) == 0) return ""
        return decodeText(memory, address + 1, abbreviations).text
    }

    // Le proprietà sono in ordine decrescente; ognuna inizia con un byte: 32 * (lunghezza - 1) + numero.
    private fun firstPropertyAddress(objectNumber: Int): Int {
        val address = propertiesAddress(objectNumber)
        return address + 1 + readByte(memory, address) * 2
    }

    private fun findProperty(objectNumber: Int, property: Int): Int {
        var address = firstPropertyAddress(objectNumber)
        while (true) {
            val sizeByte = readByte(memory, address)
            if (sizeByte == 0) return 0
            val number = sizeByte and 0x1F
            if (number == property) return address
            if (number < property) return 0
            address += 1 + (sizeByte shr 5) + 1
        }
    }

    fun propertyDataAddress(objectNumber: Int, property: Int): Int {
        val address = findProperty(objectNumber, property)
        return if (address == 0) 0 else address + 1
    }

    fun propertyLength(dataAddress: Int): Int {
        if (dataAddress == 0) return 0
        return (readByte(memory, dataAddress - 1) shr 5) + 1
    }

    fun property(objectNumber: Int, property: Int): Int {
        val dataAddress = propertyDataAddress(objectNumber, property)
        if (dataAddress == 0) return readWord(memory, tableAddress + (property - 1) * 2)
        return if (propertyLength(dataAddress) == 1) readByte(memory, dataAddress) else readWord(memory, dataAddress)
    }

    fun setProperty(objectNumber: Int, property: Int, value: Int) {
        val dataAddress = propertyDataAddress(objectNumber, property)
        check(dataAddress != 0) { "L'oggetto $objectNumber non ha la proprietà $property" }
        if (propertyLength(dataAddress) == 1) writeByte(memory, dataAddress, value) else writeWord(memory, dataAddress, value)
    }

    // Con 0 restituisce la prima proprietà; restituisce 0 dopo l'ultima.
    fun nextProperty(objectNumber: Int, property: Int): Int {
        val address = if (property == 0) {
            firstPropertyAddress(objectNumber)
        } else {
            val found = findProperty(objectNumber, property)
            check(found != 0) { "L'oggetto $objectNumber non ha la proprietà $property" }
            found + 1 + (readByte(memory, found) shr 5) + 1
        }
        return readByte(memory, address) and 0x1F
    }
}
