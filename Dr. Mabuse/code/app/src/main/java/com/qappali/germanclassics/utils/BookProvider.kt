package com.qappali.germanclassics.utils

import com.qappali.germanclassics.R
import com.qappali.germanclassics.entity.Book

object BookProvider {
    fun getBooks(): List<Book> {
        return listOf(
            Book("Henrietta Temple: A Love Story", "Earl of Beaconsfield Benjamin Disraeli", "book_1.pdf", R.drawable.book_1, "Classic", "\"War and Peace\" by graf Leo Tolstoy is a literary work published in 1869. Set during the Napoleonic Wars, it chronicles the French invasion of Russia through five interlocking narratives following different Russian aristocratic families. The work blends fictional storytelling with philosophical discussions about history, war, and power. Tolstoy himself hesitated to classify it, saying it is \"not a novel, even less is it a poem, and still less a historical chronicle.\" ", "ENG", "3h 15m", 124),
            Book("Dr. Mabuse, der Spieler Roman", "Norbert Jacques", "book_2.pdf", R.drawable.book_2, "Literature", "\"Treasure Island\" by Robert Louis Stevenson is an adventure novel published in 1883. When young Jim Hawkins discovers a mysterious treasure map in a dead pirate's sea chest, he sets sail with a crew to find Captain Flint's legendary buried gold. But aboard the ship Hispaniola lurks danger: the charming one-legged cook Long John Silver leads a band of mutinous pirates with their own deadly plans. On a remote island filled with ... ", "ENG", "5h 45m", 284),
            Book(" Calculus Made Easy", " Silvanus Thompson", "book_3.pdf", R.drawable.book_3, "Classic", "\"The Works of Edgar Allan Poe — Volume 2\" by Edgar Allan Poe is a collection of literary works, including short stories and essays, written during the early to mid-19th century. This volume contains a range of tales that delve into themes of mystery, horror, and the uncanny, showcasing Poe's mastery of suspenseful and psychological storytelling. Notable pieces include \"The Purloined Letter,\" which features the brilliant detective C. Auguste Dupin as he ...", "ENG", "7h 10m", 312),
            Book("The Countess of Pembroke's Arcadia", "Philip Sidney", "book_4.pdf", R.drawable.book_4, "Literature", "An exciting detective fiction novel filled with mystery, intrigue, and clever deductions.", "ENG", "6h 20m", 298),
            Book("The Kama Sutra of Vatsyayana", "Vatsyayana", "book_5.pdf", R.drawable.book_5, "Educational", "\"Dracula\" by Bram Stoker is a Gothic horror novel published in 1897. Told through letters, diary entries, and newspaper articles, the story follows solicitor Jonathan Harker's terrifying encounter with Count Dracula in Transylvania. When the vampire Count travels to England and begins preying on victims in Whitby, a small group led by Professor Abraham Van Helsing must hunt him down. This seminal work of Gothic fiction has become the centrepiece of vampire ... .", "ENG", "2h 40m", 96),
            Book("The Interesting Narrative of the Life of Olaudah Equiano, Or Gustavus Vassa, The African", "Olaudah Equiano", "book_6.pdf", R.drawable.book_6, "Educational", "his eBook is for the use of anyone anywhere in the United States and most other parts of the world at no cost and with almost no restrictions whatsoever. You may copy it, give it away or re-use it under the terms of the Project Gutenberg License included with this eBook or online at www.gutenberg.org. If you are not located in the United States, you will have to check the laws of the country where you are located before using this eBook..", "ENG", "3h 05m", 112),
            Book("The murder of Roger Ackroyd", "Agatha Christie", "book_7.pdf", R.drawable.book_7, "Philosophy", "\"Twenty years after\" by Alexandre Dumas and Auguste Maquet is a novel serialized from January to August 1845. D'Artagnan, still a lowly lieutenant after two decades, is summoned by the despised Cardinal Mazarin during France's brewing rebellion. Tasked with reuniting the legendary musketeers, he tracks down his old friends—now scattered across vastly different lives. As political turmoil engulfs both France and England during the English Civil War, the four heroes must navigate ...", "ENG", "4h 15m", 182),
            Book("The Blue Lagoon: A Romance", "H. De Vere Stacpoole", "book_8.pdf", R.drawable.book_8, "History", "\"The King in Yellow\" by Robert W. Chambers is a collection of short stories published in 1895. The book opens with supernatural horror tales connected by a forbidden play that drives readers to madness. A mysterious entity called the King in Yellow, an eerie Yellow Sign, and the cursed play itself haunt the first four stories, set in a future 1920s America and Paris. The collection gradually shifts tone, ending with romantic ...", "ENG", "6h 40m", 320),
            Book("Grimms' Fairy Tales", "Jacob Grimm and Wilhelm Grimm", "book_9.pdf", R.drawable.book_9, "Fiction", "A gripping classic western tale filled with gunfights, lawmen, and desert adventure.", "ENG", "5h 10m", 240),
            Book("The Lives of the Twelve Caesars, Complete", "Suetonius", "book_10.pdf", R.drawable.book_10, "Classic", "The legendary epic story of Captain Ahab's obsessive quest to defeat the white whale, Moby Dick.", "ENG", "18h 30m", 635),
            Book("Robert Orange", "John Oliver Hobbes", "book_11.pdf", R.drawable.book_11, "Classic", "The classic romance novel detailing the emotional development of Elizabeth Bennet and Mr. Darcy.", "ENG", "9h 50m", 412)
        )
    }

    fun getCategory(category: String): List<Book> {
        return if (category == "All Books") getBooks() 
        else getBooks().filter { it.category == category }
    }

    fun getBookByTitle(title: String): Book? {
        return getBooks().firstOrNull { it.title == title }
    }
}
