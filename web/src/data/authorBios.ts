/**
 * Short author notes for the library. One entry per writer, reused by every book of theirs,
 * so the page can say something about the person without repeating a paragraph in 300 files.
 * Years and facts are the standard ones; the judgements are the site's own.
 */

export interface AuthorBio {
  years: string;
  bio: string;
}


/**
 * Name variants in the library metadata that point at the same person.
 */
export const authorAlias: Record<string, string> = {
  'Miguel de Cervantes Saavedra': 'Cervantes Saavedra',
  'Anton Pavlovich Chekhov': 'Anton Chekhov',
  'Fyodor Dostoevsky': 'Fyodor Dostoyevsky',
  'Guy de Maupassant': 'Guy De Maupassant',
  'Mary Wollstonecraft Shelley': 'Mary Shelley',
  'graf Leo Tolstoy': 'Leo Tolstoy',
  'Thomas Hardy': 'Thomas Hardy',
  'Herman Melville': 'Herman Melville',
  'E. M. Berens': {
    years: 'fl. 1880s',
    bio: 'A Victorian author of schoolbooks on classical mythology. Almost nothing is recorded of him beyond the books, which were written to be learned by heart.',
  },
  'Helga Sandburg': {
    years: '1918–2014',
    bio: 'Carl Sandburg’s daughter, a poet and novelist who wrote the introduction and edited her father’s late work. Her own fiction is out of print.',
  },
  'Henry Clews': {
    years: '1834–1923',
    bio: 'A Birmingham-born banker who moved to New York, survived the panic of 1857, and became a partner in one of the firms that financed the Union. His memoir is gossip with a balance sheet.',
  },
  'Amelia E. Barr': {
    years: '1831–1919',
    bio: 'An English novelist who moved to Texas, lost her husband and three children to yellow fever, and supported the survivors by writing. She published over seventy books.',
  },
  'Alfred Ollivant': {
    years: '1874–1927',
    bio: 'An English clergyman’s son who wrote about the Border country and about dogs. His novel Owd Bob was a bestseller and is the reason he is remembered at all.',
  },
  'Jack Lait': {
    years: '1883–1954',
    bio: 'A New York tabloid editor who wrote the “Confidential” guides with Lee Mortimer. They were read for scandal and withdrawn for libel.',
  },
  'Compton MacKenzie': {
    years: '1883–1972',
    bio: 'A prolific Scottish novelist, memoirist and broadcaster. He wrote Whisky Galore and a great deal else, and was once described as the most readable man in Britain.',
  },
  'Walter Adolphe Roberts': {
    years: '1886–1962',
    bio: 'A Jamaican-born poet and journalist who wrote mysteries to pay the bills and poetry for himself.',
  },
  'Natalie Sumner Lincoln': {
    years: '1881–1935',
    bio: 'An American writer of detective novels set in Washington, where she lived. She published over twenty books and is now remembered mostly by collectors.',
  },
  'D. L. Moody': {
    years: '1837–1899',
    bio: 'An American evangelist who left a shoe shop for the pulpit and addressed millions in Britain and America. His sermons were transcribed by stenographers and sold as books.',
  },
  'Edgar Saltus': {
    years: '1855–1921',
    bio: 'An American novelist of the decadent school, admired by a small audience and prosecuted by none. He wrote about money, sex and boredom in a prose he intended to be dangerous.',
  },
  'E. A. Wyke-Smith': {
    years: '1870–1935',
    bio: 'An English writer and illustrator who produced one children’s fantasy that mattered. Tolkien read it to his children and said it influenced The Hobbit.',
  },
  'James Branch Cabell': {
    years: '1879–1958',
    bio: 'A Virginian genealogist and novelist whose ironic romances were briefly scandalous and then unfashionable. He wrote a book about his own critical reception, which is the most interesting thing about him.',
  },
  'Kate Norgate': {
    years: '1853–1935',
    bio: 'An English historian who worked without a university post and wrote the standard Victorian account of the Angevin kings.',
  },
  'Donn Byrne': {
    years: '1889–1928',
    bio: 'An Irish-American novelist who wrote about rural Ireland and New York, and died at thirty-nine in a car accident.',
  },
  'Carolyn Wells': {
    years: '1862–1942',
    bio: 'An American librarian, poet and detective novelist who wrote over 170 books, including the Fleming Stone mysteries and a series of parodies of Sherlock Holmes.',
  },
  'George Gillespie': {
    years: '1613–1648',
    bio: 'A Scottish Presbyterian minister and commissioner at the Westminster Assembly, who died at thirty-five. His collected works are a record of the arguments that shaped Reformed theology.',
  },
  'Hereward Carrington': {
    years: '1880–1958',
    bio: 'A British psychical researcher who wrote popular books on astronomy and the paranormal, and investigated mediums for the Society for Psychical Research.',
  },
  'Herman Whitaker': {
    years: '1867–1919',
    bio: 'An American journalist and novelist who wrote about the West and about Mexico, where he reported during the revolution.',
  },
  'Sir Edward Tyas Cook': {
    years: '1857–1919',
    bio: 'A journalist and editor of the Daily News, who wrote the standard life of Florence Nightingale from her letters.',
  },
  'Antonio Pigafetta': {
    years: 'c. 1491–1534',
    bio: 'A Venetian scholar who joined Magellan’s voyage as a supernumerary and kept the journal that is our main source for it. Eighteen of the two hundred and seventy men returned.',
  },
  'Franklin W. Dixon': {
    years: '1927–',
    bio: 'A house pseudonym of the Stratemeyer Syndicate, used by several writers for the Hardy Boys. The name was invented to look like one author and has stayed in print for a century.',
  },
  'Henry van Dyke Jr.': {
    years: '1852–1933',
    bio: 'An American Presbyterian minister, professor of literature at Princeton, and the author of the story that became a Christmas standard.',
  },
  'John Dewey': {
    years: '1859–1952',
    bio: 'An American philosopher and educational reformer who argued that thinking is a practical activity and that schools should be organised around it. He wrote for teachers rather than for other philosophers.',
  },
  'Louise Manly': {
    years: '1864–1934',
    bio: 'A Southern educator and compiler, best known for the reference works she assembled on American literature.',
  },
  'Archibald Clavering Gunter': {
    years: '1847–1907',
    bio: 'An English-born American stockbroker who wrote a bestselling novel in a fortnight and then founded his own publishing house to sell it.',
  },
  'Herbert Gorman': {
    years: '1893–1954',
    bio: 'An American novelist and biographer who wrote a life of James Joyce with Joyce’s cooperation and interference.',
  },
  'Henry Wade': {
    years: '1887–1956',
    bio: 'The pen name of Sir Henry Aubrey-Fletcher, a baronet and magistrate who wrote detective novels with an unusual interest in police procedure.',
  },
  'C. H. Spurgeon': {
    years: '1834–1892',
    bio: 'The most popular preacher in Victorian London, whose sermons were printed weekly and sold in millions. He lectured his students on illustration because he used so many.',
  },
  'Arthur B. Reeve': {
    years: '1880–1936',
    bio: 'An American journalist who created Craig Kennedy, the first scientific detective, and filled the stories with the technology of 1910: lie detectors, radios, microscopes.',
  },
  'Ida Tarbell': {
    years: '1857–1944',
    bio: 'An investigative journalist who grew up in the Pennsylvania oil fields and later dismantled Standard Oil in a series of articles. Her memoir is about the work rather than the fame.',
  },
  'Francis Hobart Herrick': {
    years: '1858–1940',
    bio: 'An American biologist and biographer of Audubon, who worked from the artist’s own journals and account books.',
  },
  'Edgar Wallace': {
    years: '1875–1932',
    bio: 'A London crime reporter who wrote over 170 novels, plays and screenplays at enormous speed. He died in Hollywood while drafting King Kong.',
  },
  'Arthur Ransome': {
    years: '1884–1967',
    bio: 'A journalist who reported from Russia during the revolution and later wrote Swallows and Amazons. He sailed, fished and wrote about both with equal seriousness.',
  },
  'Oliver Optic': {
    years: '1822–1897',
    bio: 'William Taylor Adams, a Massachusetts schoolmaster who wrote over a hundred books for boys and edited a magazine for them.',
  },
  'John Meade Falkner': {
    years: '1858–1932',
    bio: 'An English antiquarian and businessman who wrote three novels, one of which is a classic ghost story. He spent his working life in the arms trade and his holidays in cathedrals.',
  },
  'Mary White Rowlandson': {
    years: 'c. 1637–1711',
    bio: 'A minister’s wife taken captive in 1676 during King Philip’s War and ransomed three months later. Her account was the first American bestseller.',
  },
  'Crane Brinton': {
    years: '1898–1968',
    bio: 'An American historian at Harvard who compared revolutions as a natural historian compares specimens. The Anatomy of Revolution was written to be argued with.',
  },
  'John Donne': {
    years: '1572–1631',
    bio: 'A London ironmonger’s son who became a soldier, a secretary, and finally Dean of St Paul’s. He wrote the best love poems and the best religious poems in English, sometimes in the same metre.',
  },
  'Thomas Peckett Prest': {
    years: '1810–1859',
    bio: 'A hack writer for the penny dreadfuls, who with James Malcolm Rymer produced the serial that became Sweeney Todd. He wrote to order, at speed, for a new readership.',
  },
  'J. E. Heeres': {
    years: '1858–1932',
    bio: 'A Dutch colonial historian who edited the documents of the early Dutch voyages for a scholarly public.',
  },
  'Diogenes Laertius': {
    years: 'fl. 3rd century',
    bio: 'An otherwise unknown biographer who compiled the lives of the Greek philosophers from earlier sources, including gossip, letters and invented anecdotes.',
  },
  'Jacques Futrelle': {
    years: '1875–1912',
    bio: 'An American journalist who invented Professor Augustus S. F. X. Van Dusen, “the Thinking Machine”. He died on the Titanic, having refused a place in a lifeboat.',
  },
  'Jonathan Swift': {
    years: '1667–1745',
    bio: 'An Anglo-Irish clergyman who wrote the greatest prose satire in English and spent his last years in a silence his friends attributed to illness. He was appointed Dean of St Patrick’s as a punishment and made it a platform.',
  },
  'J. Storer Clouston': {
    years: '1870–1944',
    bio: 'An Orkney historian and novelist who wrote detective fiction and comic novels, and served as Secretary to the Orkney Islands Council.',
  },
  'Philip Sidney': {
    years: '1554–1586',
    bio: 'A courtier, diplomat and poet who died at thirty-one of a wound at Zutphen. He wrote the Arcadia for his sister and never saw it printed.',
  },
  'Walter Carruthers Sellar': {
    years: '1898–1951',
    bio: 'A Scottish schoolmaster who wrote 1066 and All That with a colleague as a private joke about the history teaching they had endured.',
  },
  'Oliver Goldsmith': {
    years: '1728–1774',
    bio: 'An Irish novelist, poet and playwright who wrote for the booksellers to pay debts, and produced three works that are still read in three different genres.',
  },
  'Anthony Trollope': {
    years: '1815–1882',
    bio: 'A Post Office surveyor who wrote before breakfast every day and published forty-seven novels. He was accused of being mechanical for having a timetable, which he thought absurd.',
  },
};

export const authorBios: Record<string, AuthorBio> = {
  'Agatha Christie': {
    years: '1890–1976',
    bio: 'Devon-born, trained as a pharmacist, and she learned poisons well enough to use them for fifty years of plots. Christie wrote sixty-six detective novels and invented the two conventions the genre still runs on: the closed circle of suspects, and the ending that reorganises everything you have already read. She is the best-selling novelist of any kind, which is a fact she treated with mild embarrassment.',
  },
  'Arthur Conan Doyle': {
    years: '1859–1930',
    bio: 'Edinburgh-trained physician who could not make a living from medicine and made one from a detective instead. Doyle wrote history, spiritualist tracts and a profitable Sherlock Holmes, and spent decades trying to kill the character off. He was knighted for a Boer War pamphlet rather than for the stories, which he minded more than he admitted.',
  },
  'Jules Verne': {
    years: '1828–1905',
    bio: 'A Nantes stockbroker’s son who wrote for the theatre until a publisher talked him into travel adventures with the science spelled out. Verne did the research himself, from ships’ logs and engineering manuals, and his best books are less about the future than about the machinery people already had and the places they had not yet reached.',
  },
  'Jane Austen': {
    years: '1775–1817',
    bio: 'Wrote six novels in the quiet of Hampshire and published four of them anonymously. Her subject was the small print of courtship: money, property, who may speak first, and what a person will admit to wanting. The irony is so steady that readers still mistake it for gentleness.',
  },
  'Charles Dickens': {
    years: '1812–1870',
    bio: 'Left school at twelve to work in a boot-blacking factory while his father sat in a debtors’ prison, and never stopped writing about children who were owed something. He published in monthly parts, edited two magazines, gave public readings until his voice failed, and made the Victorian novel a mass form.',
  },
  'Mark Twain': {
    years: '1835–1910',
    bio: 'Samuel Clemens took a riverboat pilot’s word for a pen name and spent the rest of his life explaining things in the plainest American available. He was a printer, a miner, a reporter and a bankrupt publisher, and the voice in his best books is a careful imitation of a man who has nothing to prove.',
  },
  'Oscar Wilde': {
    years: '1854–1900',
    bio: 'Dublin-born, Oxford-polished, and famous before he had written anything worth keeping. His comedies are machines for making epigrams, and they still work. Two years of hard labour for “gross indecency” ended his career; he died in Paris at forty-six owing money to the hotel.',
  },
  'H. G. Wells': {
    years: '1866–1946',
    bio: 'A draper’s apprentice who won a scholarship to biology and turned the new sciences into stories at speed. Wells wrote the first novels about time travel and invisible men, then spent forty years writing utopias and arguments, and was disappointed by nearly all of it.',
  },
  'H. P. Lovecraft': {
    years: '1890–1937',
    bio: 'Providence recluse who wrote for pulp magazines, corrected other people’s manuscripts for a penny a word, and died poor and largely unread. His method was to withhold the monster and describe the narrator’s reaction instead. The influence is enormous; the prose is an acquired taste.',
  },
  'G. K. Chesterton': {
    years: '1874–1936',
    bio: 'A London journalist who argued in paragraphs and thought in paradoxes. Chesterton wrote Father Brown to prove that a detective story could be a moral one, and he was generous to his opponents in a way that annoyed them more than insult would have.',
  },
  'Robert Louis Stevenson': {
    years: '1850–1894',
    bio: 'Edinburgh engineer’s son who went to law, then to sea, then to Samoa for his lungs. Stevenson wrote adventure, horror and verse with the same unhurried sentence, and died at forty-four with a novel unfinished on the desk.',
  },
  'Joseph Conrad': {
    years: '1857–1924',
    bio: 'Józef Korzeniowski went to sea at seventeen, sailed for twenty years, then wrote in his third language. His subject is what a person does when nobody is watching and the rules have stopped applying, and he is suspicious of every character who claims to be civilised.',
  },
  'Franz Kafka': {
    years: '1883–1924',
    bio: 'Prague insurance clerk who wrote at night and asked his friend to burn the manuscripts. Max Brod did not, which is why we have the novels. Kafka’s sentences are flat and exact, and the situations are impossible in a way that feels administrative rather than fantastic.',
  },
  'Leo Tolstoy': {
    years: '1828–1910',
    bio: 'Count, soldier, landowner, novelist, then a moralist who gave most of it up. Tolstoy distrusted fiction late in life and wrote pamphlets instead, but the novels remain the widest account anyone has given of how a society works and what it costs to live in one.',
  },
  'Fyodor Dostoyevsky': {
    years: '1821–1881',
    bio: 'Arrested at twenty-eight for reading the wrong books, taken to be shot, reprieved at the last minute, and sent to Siberia for four years. Everything he wrote afterwards argues with that reprieve. He wrote fast, in instalments, for money, and the mess is part of the force.',
  },
  'Herman Melville': {
    years: '1819–1891',
    bio: 'Went whaling at nineteen, jumped ship, and turned the voyage into a career that ended in the customs house. Melville was famous at thirty and forgotten at fifty. He wrote Moby-Dick in a year of furious reading, and it sold badly enough to end his market.',
  },
  'Nathaniel Hawthorne': {
    years: '1804–1864',
    bio: 'A Salem custom-house official who traced his family back to a judge at the witch trials and never quite got over it. Hawthorne wrote about guilt as an inheritance, in prose that is slower and more exact than his contemporaries thought necessary.',
  },
  'Louisa May Alcott': {
    years: '1832–1888',
    bio: 'Wrote for money from the age of fifteen, nursed wounded soldiers in the Civil War, and produced the book that made her rich when a publisher asked for “a girls’ story”. She preferred thrillers and never entirely forgave the success of the gentle one.',
  },
  'L. M. Montgomery': {
    years: '1874–1942',
    bio: 'Prince Edward Island schoolteacher who published Anne of Green Gables after years of rejection slips and then wrote sequels she found increasingly tedious. Her best pages are about landscape and about the private life of a person who talks too much.',
  },
  'L. Frank Baum': {
    years: '1856–1919',
    bio: 'Failed salesman, failed newspaperman, and a father who told his children stories until one of them asked him to write the good one down. Baum spent the rest of his life trying to repeat The Wizard of Oz, and never did.',
  },
  'J. M. Barrie': {
    years: '1860–1937',
    bio: 'A Scottish journalist turned playwright who never grew up in the way he recommended to others. Barrie wrote Peter Pan for a family of boys he was close to, and the story’s cheerfulness sits on top of a real grief about children who grow up or do not.',
  },
  'Kenneth Grahame': {
    years: '1859–1932',
    bio: 'Bank of England secretary who told riverbank stories to his son, then published them after retiring. Grahame wrote about boats, weather and the pleasure of doing nothing, and there is more melancholy in the book than the anthologies suggest.',
  },
  'Plato': {
    years: 'c. 429–347 BC',
    bio: 'Athenian aristocrat who gave up politics after watching a democracy execute his teacher, and spent the rest of his life writing dialogues in which Socrates loses arguments less often than he should. Nearly every later question about justice starts in these texts.',
  },
  'Marcus Aurelius': {
    years: '121–180',
    bio: 'Roman emperor for nineteen years, most of them at war or managing plague, and the last of the so-called good ones. The Meditations are notes to himself, never intended for publication, which is why they are short-tempered, repetitive and unusually honest about the difficulty of being fair.',
  },
  'Friedrich Nietzsche': {
    years: '1844–1900',
    bio: 'Professor of philology at twenty-four, resented by his colleagues, and ill for most of his working life. Nietzsche wrote in aphorisms because he distrusted systems, and he was read badly for a century by people who wanted a programme instead of an argument.',
  },
  'Edgar Allan Poe': {
    years: '1809–1849',
    bio: 'Orphaned, in debt, and employed as a magazine editor who reviewed everything and was paid almost nothing. Poe invented the detective story, wrote the horror tale that others still copy, and argued that a poem should be built like a machine. He died at forty under circumstances nobody has explained.',
  },
  'George Eliot': {
    years: '1819–1880',
    bio: 'Mary Ann Evans wrote under a man’s name, lived with a married man for twenty years, and translated German theology for money. Her novels are the most intelligent of the Victorian ones and the least willing to let a character off with a generous sentence.',
  },
  'William Shakespeare': {
    years: '1564–1616',
    bio: 'An actor and shareholder in a playing company, which explains more about the plays than the biographies do: they were written to be performed by a fixed group of men in a fortnight. He retired to Stratford, left no manuscripts, and the First Folio was assembled by colleagues seven years after his death.',
  },
  'Bram Stoker': {
    years: '1847–1912',
    bio: 'Dublin-born civil servant who became business manager of the Lyceum Theatre and spent thirty years looking after Henry Irving. Stoker wrote eleven novels; only the one about the vampire is read, and he knew it, having written a stage version first.',
  },
  'Mary Wollstonecraft Shelley': {
    years: '1797–1851',
    bio: 'Daughter of two political writers, wife of a poet, and the author of a novel she began at eighteen during a wet summer in Geneva. After Shelley drowned she edited his poems, wrote more novels, and supported the household by her pen.',
  },
  'Gustave Flaubert': {
    years: '1821–1880',
    bio: 'A Rouen surgeon’s son who wrote slowly, read everything, and treated the sentence as the unit of morality. He was tried for obscenity, acquitted, and spent the rest of his life on a novel about two clerks copying other people’s words.',
  },
  'Hermann Hesse': {
    years: '1877–1962',
    bio: 'Born to missionary parents, briefly a bookseller and a mechanic, and a pacifist during the First World War, which cost him his readers in Germany. Hesse wrote about the conflict between the disciplined life and the asking one, and was rediscovered by a generation that had not read him.',
  },
  'Ernest Hemingway': {
    years: '1899–1961',
    bio: 'Ambulance driver in Italy at eighteen, reporter in Paris at twenty-two, and a writer who built a style out of what he refused to say. The early stories are the strongest work; the later books are a public figure arguing with his own reputation.',
  },
  'Niccolò Machiavelli': {
    years: '1469–1527',
    bio: 'Florentine secretary for fourteen years, dismissed when the republic fell, imprisoned and tortured, then retired to a farm to write. He wrote comedies as well as political tracts, and thought of himself as a historian.',
  },
  'Thomas Hobbes': {
    years: '1588–1679',
    bio: 'Tutor to a noble family, translator of Thucydides, and a man who spent the civil war in Paris arguing for absolute sovereignty. He published Leviathan at sixty-three and was accused of atheism by almost everyone.',
  },
  'Charles Darwin': {
    years: '1809–1882',
    bio: 'A naturalist who disliked controversy, spent five years on a survey ship, and then twenty years checking his own theory before publishing it because a younger man had reached the same conclusion. His later books on earthworms and orchids are better written than the famous one.',
  },
  'David Hume': {
    years: '1711–1776',
    bio: 'Scottish philosopher and historian who wrote his best book at twenty-six and watched it sell nothing. He was cheerful, fat, and famously without religious belief in an age that minded. His History of England was the bestseller.',
  },
  'Immanuel Kant': {
    years: '1724–1804',
    bio: 'Never travelled more than a hundred miles from Königsberg, lectured on geography and anthropology to pay the bills, and rewrote philosophy in his fifties. The prose is difficult because he was inventing the vocabulary as he went.',
  },
  'Edmund Burke': {
    years: '1729–1797',
    bio: 'Irish-born MP and orator who spent decades arguing about empire, India and America before turning on the French Revolution. He was on the right side of the American question and the wrong side of his own party, and he wrote better than either.',
  },
  'John Stuart Mill': {
    years: '1806–1873',
    bio: 'Educated at home by his father from the age of three, employed by the East India Company for thirty-five years, and the most systematic liberal of the century. He wrote the Autobiography knowing it would be read as a case against his own upbringing.',
  },
  'José Rizal': {
    years: '1861–1896',
    bio: 'Filipino physician, novelist and linguist, executed by the Spanish at thirty-five. He wrote two novels in Spanish that a colony was not supposed to be able to write, and the books were used as evidence against him.',
  },
  'Sun Tzu': {
    years: 'c. 544–496 BC',
    bio: 'A Chinese strategist about whom almost nothing is certain, including whether he was one person. The thirteen chapters attributed to him are probably a compilation, and they have been read as strategy, management and philosophy ever since.',
  },
  'Confucius': {
    years: '551–479 BC',
    bio: 'A minor official in the state of Lu who taught students, failed to get a government post he thought he deserved, and left no writings. The Analects are his students’ notes, which is why they sound like a teacher rather than a system.',
  },
  'Laozi': {
    years: 'c. 6th century BC',
    bio: 'Traditionally an archive keeper who rode west and wrote eighty-one chapters at the request of a guard. Historians doubt he existed in the form described; the text is a compilation, and its anonymity is part of its authority.',
  },
  'Dante Alighieri': {
    years: '1265–1321',
    bio: 'Florentine poet and politician, exiled in 1302 and never allowed home. He wrote the Comedy in exile, in Italian rather than Latin, and put his enemies in hell with their names attached.',
  },
  'Homer': {
    years: 'c. 8th century BC',
    bio: 'Nothing is known, including whether one person wrote both poems. The Iliad and the Odyssey came out of an oral tradition and were fixed in writing at some point in the sixth century; the scholarship is a history of arguments about that sentence.',
  },
  'Cervantes Saavedra': {
    years: '1547–1616',
    bio: 'Soldier at Lepanto, captive in Algiers for five years, tax collector, and repeatedly in debt. He was fifty-eight when the first part of Don Quixote appeared and it made him famous too late to make him comfortable.',
  },
  'Alexandre Dumas': {
    years: '1802–1870',
    bio: 'A dramatist who turned to serial novels and employed a workshop of collaborators. Dumas was extravagant, generous and frequently bankrupt, and the best of his books have a speed that no careful writer could imitate.',
  },
  'Victor Hugo': {
    years: '1802–1885',
    bio: 'Poet, novelist, senator and exile. Hugo spent nineteen years on the Channel Islands after opposing Napoleon III and wrote his largest books there, sending the manuscripts back to Paris by post.',
  },
  'Anton Chekhov': {
    years: '1860–1904',
    bio: 'A doctor who wrote comic stories for magazines to support his family, then kept writing after the practice took over. He said medicine was his wife and literature his mistress, and died of tuberculosis in a German spa at forty-four.',
  },
  'Guy De Maupassant': {
    years: '1850–1893',
    bio: 'A clerk in the Ministry of Education who was trained by Flaubert and wrote three hundred stories in a decade. He contracted syphilis young, went mad at forty, and died in an asylum.',
  },
  'Henrik Ibsen': {
    years: '1828–1906',
    bio: 'Norwegian apothecary’s assistant who ran a theatre that failed, then left for twenty-seven years of self-imposed exile in Italy and Germany. He wrote the plays that made the modern stage argue in public.',
  },
  'Bernard Shaw': {
    years: '1856–1950',
    bio: 'Dublin-born, London-based, a vegetarian, a socialist and the most argumentative playwright of his age. Shaw wrote prefaces longer than his plays and reviews sharper than either.',
  },
  'Charlotte Brontë': {
    years: '1816–1855',
    bio: 'A parson’s daughter who taught, was a governess, and wrote in secret with her sisters. She outlived them by six years and died in pregnancy, having published four novels and edited her sister’s work.',
  },
  'Walt Whitman': {
    years: '1819–1892',
    bio: 'Printer, teacher, journalist and hospital volunteer during the Civil War. Whitman published Leaves of Grass at his own expense in 1855 and spent the next thirty-seven years revising it, adding poems and removing others.',
  },
  'Benjamin Franklin': {
    years: '1706–1790',
    bio: 'Printer, inventor, postmaster and diplomat, the fifteenth of seventeen children and largely self-taught. He wrote the Autobiography in four sittings over nineteen years and never finished it.',
  },
  'Frederick Douglass': {
    years: '1818–1895',
    bio: 'Born into slavery in Maryland, taught himself to read, escaped at twenty, and spent the rest of his life as an editor, orator and officeholder. He wrote three autobiographies because readers kept doubting the first.',
  },
  'Friedrich Wilhelm Nietzsche': {
    years: '1844–1900',
    bio: 'Professor of philology at twenty-four, ill for most of his working life, and unpublished in any meaningful sense until after his collapse. He wrote in aphorisms because he distrusted systems, and he was read badly for a century by people who wanted a programme instead of an argument.',
  },
  'Henry Seton Merriman': {
    years: '1862–1903',
    bio: 'The pen name of Henry Stacpoole, a shipping clerk’s son who wrote nineteen novels about money, politics and the sea before dying at forty. He sold well in his lifetime and is now almost entirely unread.',
  },
  'Dorothy M. Richardson': {
    years: '1873–1957',
    bio: 'A schoolteacher and clerk who wrote Pilgrimage, a sequence of twelve novels about one woman’s consciousness, published between 1915 and 1938. She is the first English novelist to make interior life the whole of the form.',
  },
  'Hilaire Belloc': {
    years: '1870–1953',
    bio: 'French-English Catholic writer, MP for four years, and a man who argued in prose for sixty. Belloc wrote history, verse for children, travel books about boats, and a great deal of controversy that has not worn well.',
  },
  'Edgar Rice Burroughs': {
    years: '1875–1950',
    bio: 'Failed at a dozen jobs before writing pulp science fiction at thirty-six. Burroughs produced a book a year for four decades, invented Tarzan, and treated plot as a delivery mechanism for speed.',
  },
  'H. C. McNeile': {
    years: '1888–1937',
    bio: 'A Royal Engineers officer who survived the Somme and wrote thrillers under the name Sapper. His hero Bulldog Drummond was enormously popular and is a useful measure of what interwar Britain wanted to believe about itself.',
  },
  'Tobias Smollett': {
    years: '1721–1771',
    bio: 'A ship’s surgeon who turned his voyages into novels, edited a magazine, translated Cervantes, and died in Italy with his health gone. Smollett wrote faster and coarser than his rivals and Dickens learned from him.',
  },
  'Aristophanes': {
    years: 'c. 446–386 BC',
    bio: 'The only comic playwright of classical Athens whose work survives, which means eleven plays out of perhaps forty. He mocked politicians by name, put them on stage, and won prizes for it.',
  },
  'Dorothy Sayers': {
    years: '1893–1957',
    bio: 'One of the first women to take a degree at Oxford, a copywriter for an advertising agency, and the inventor of Lord Peter Wimsey. She gave up detective fiction for Dante and translated the Divine Comedy into terza rima.',
  },
  'George MacDonald': {
    years: '1824–1905',
    bio: 'A Scottish Congregational minister who was asked to leave his pulpit for preaching that God would save everyone. He wrote fairy tales, novels and sermons, and both Lewis and Tolkien acknowledged the debt.',
  },
  'A. E. W. Mason': {
    years: '1865–1948',
    bio: 'Actor, playwright, MP and novelist, and the creator of Inspector Hanaud. Mason was the first writer to make a detective’s method explicit as a piece of psychology rather than a trick.',
  },
  'Charlotte M. Yonge': {
    years: '1823–1901',
    bio: 'Victorian novelist and editor, author of over a hundred books, most of them about families in cathedral towns. She was deeply conservative and wrote better than her opinions allowed her to admit.',
  },
  'Anna Katharine Green': {
    years: '1846–1935',
    bio: 'American poet and novelist who wrote The Leavenworth Case in 1878 and is usually credited as the first woman to write a successful detective novel. Her plots turn on legal procedure, which she researched.',
  },
  'Fergus Hume': {
    years: '1859–1932',
    bio: 'New Zealand-born lawyer who wrote The Mystery of a Hansom Cab in 1886, sold it outright for fifty pounds, and watched it become the best-selling detective novel of the century. He wrote over a hundred more and none of them matched it.',
  },
  'Jane C. Loudon': {
    years: '1807–1858',
    bio: 'Writer on gardening and domestic economy, and the author of The Mummy!, a science fiction novel published anonymously in 1827. She wrote it to pay debts and did not think of it as literature.',
  },
  'John Buchan': {
    years: '1875–1940',
    bio: 'Scottish barrister, publisher, MP and eventually Governor General of Canada. He wrote The Thirty-Nine Steps in a few weeks while ill, and it invented the chase thriller as a form.',
  },
  'Sheridan Le Fanu': {
    years: '1814–1873',
    bio: 'Dublin magazine publisher and ghost-story writer, working in the tradition that produced Dracula. He wrote under several names, owned a newspaper, and was known for never explaining his ghosts.',
  },
  'James Joyce': {
    years: '1882–1941',
    bio: 'Dublin-born, self-exiled at twenty-two, and supported for years by patrons and by teaching English in Trieste and Zurich. Joyce rewrote the novel twice, once as interior monologue and once as a dream, and spent seventeen years on the second.',
  },
  'Wilkie Collins': {
    years: '1824–1889',
    bio: 'Trained as a lawyer, friend and collaborator of Dickens, and the inventor of the sensation novel. Collins lived openly with two women, neither of whom he married, and took laudanum for gout until it took his memory.',
  },
  'Upton Sinclair': {
    years: '1878–1968',
    bio: 'A prolific socialist writer who researched his novels on location and published them himself when publishers refused. He won the Pulitzer at ninety and complained that people had read The Jungle for the food and not the argument.',
  },
  'William James': {
    years: '1842–1910',
    bio: 'A trained physician who became a psychologist and then a philosopher, and the first person to teach the subject in America. James wrote in a plain, exploratory prose and treated his own depression as data.',
  },
  'Adam Smith': {
    years: '1723–1790',
    bio: 'A Scottish moral philosopher who lectured on rhetoric and jurisprudence before writing about markets. He published The Wealth of Nations in 1776 and considered the earlier Theory of Moral Sentiments his better book.',
  },
  'Ambrose Bierce': {
    years: '1842–1914',
    bio: 'A Union soldier at seventeen, a journalist in San Francisco, and a writer of short, exact, brutal stories. He went to Mexico in 1913 to report on the revolution and disappeared.',
  },
  'Boethius': {
    years: 'c. 477–524',
    bio: 'A Roman senator and consul who was imprisoned and executed for treason by the Ostrogothic king he had served. He wrote the Consolation in prison, in prose and verse, without naming the faith he died for.',
  },
  'Carl von Clausewitz': {
    years: '1780–1831',
    bio: 'A Prussian officer who fought against Napoleon, then spent twelve years writing a theory of war and died before finishing it. His wife published the manuscript.',
  },
  'Charlotte Perkins Gilman': {
    years: '1860–1935',
    bio: 'A sociologist, lecturer and writer who was prescribed a rest cure for depression and wrote The Yellow Wallpaper to argue against it. She sent a copy to the doctor who had prescribed it.',
  },
  'Edith Nesbit': {
    years: '1858–1924',
    bio: 'A socialist and the first writer to put contemporary children into fantasy without condescension. Nesbit supported a large household with her pen and wrote over sixty books, many of them in a hurry.',
  },
  'Elizabeth Cleghorn Gaskell': {
    years: '1810–1865',
    bio: 'The wife of a Manchester Unitarian minister, writing about industrial poverty from the inside. Her biography of Charlotte Brontë was commissioned by Brontë’s father and caused a scandal by telling the truth.',
  },
  'Elizabeth Von Arnim': {
    years: '1866–1941',
    bio: 'Born in Sydney, raised in England, married to a German count, and the author of a novel about a month in Italy that sold enormously in 1922. She wrote it after a period she described as the worst of her life.',
  },
  'Emily Brontë': {
    years: '1818–1848',
    bio: 'Published one novel and a book of poems and died at thirty. She rarely left the parsonage at Haworth, kept her writing private, and was described by her sister as stronger than any of them.',
  },
  'Ernst Jünger': {
    years: '1895–1998',
    bio: 'A soldier who was wounded seven times, an entomologist, and a writer who outlived the century and most of his readers. His war diary is admired for its prose and argued over for its politics.',
  },
  'F. Scott Fitzgerald': {
    years: '1896–1940',
    bio: 'Named after a distant cousin of the national anthem’s author, famous at twenty-three, broke by thirty, and dead in Hollywood at forty-four. He wrote about the rich from close up and never pretended it was sympathy.',
  },
  'Flavius Josephus': {
    years: '37–c. 100',
    bio: 'A Jewish commander in Galilee who surrendered to the Romans, predicted that Vespasian would become emperor, and spent the rest of his life writing history for imperial patrons.',
  },
  'Friedrich Engels': {
    years: '1820–1895',
    bio: 'A Manchester mill owner’s son who investigated the conditions his own class created, then spent fifty years editing and finishing Marx’s work. He was the better writer of the two.',
  },
  'Fyodor Dostoevsky': {
    years: '1821–1881',
    bio: 'Arrested at twenty-eight, taken to be shot, reprieved at the last minute, and sent to Siberia for four years. Everything he wrote afterwards argues with that reprieve.',
  },
  'Gaston Leroux': {
    years: '1868–1927',
    bio: 'A Parisian court reporter and travel writer who turned to detective fiction. He wrote The Phantom of the Opera as a serial and it has outlived everything else he published.',
  },
  'Guy de Maupassant': {
    years: '1850–1893',
    bio: 'A clerk in the Ministry of Education, trained by Flaubert, and the author of three hundred stories in a decade. He went mad at forty and died in an asylum.',
  },
  'Hans Christian Andersen': {
    years: '1805–1875',
    bio: 'A shoemaker’s son from Odense who went to Copenhagen to be an actor, failed, and became a writer instead. His fairy tales were written for adults as much as children, and he read them aloud in drawing rooms across Europe.',
  },
  'Harriet Jacobs': {
    years: '1813–1897',
    bio: 'Escaped slavery and spent seven years hiding in a crawlspace above her grandmother’s shed before reaching the North. She wrote her account herself, after an abolitionist editor pressed her to let him “improve” it.',
  },
  'Henry David Thoreau': {
    years: '1817–1862',
    bio: 'A pencil-maker, surveyor and friend of Emerson, who spent two years at Walden Pond and two nights in jail for refusing to pay a tax. He published little in his lifetime and left the manuscript of Walden to be revised seven times.',
  },
  'Henry Fielding': {
    years: '1707–1754',
    bio: 'A playwright whose satirical comedies caused the licensing act, then a barrister and a magistrate, then the author of the novels that made the form respectable. He wrote Tom Jones in eighteen months and died at forty-seven.',
  },
  'Henry James': {
    years: '1843–1916',
    bio: 'Born in New York, settled in England, and spent his life writing about people who cannot quite say what they mean. He rewrote his early novels for a collected edition and made them harder.',
  },
  'Henryk Sienkiewicz': {
    years: '1846–1916',
    bio: 'A Polish journalist and novelist who wrote historical fiction to strengthen a nation without a state. He won the Nobel Prize in 1905 and was, in his own country, more than a writer.',
  },
  'Italo Svevo': {
    years: '1861–1928',
    bio: 'A Trieste businessman named Ettore Schmitz, writing in Italian that was not his first language, and ignored until Joyce — his English student — promoted him. He died after a car accident.',
  },
  'Kahlil Gibran': {
    years: '1883–1931',
    bio: 'Lebanese-American poet and painter who wrote in both Arabic and English. He was a visual artist first, and the prose poems have the quality of captions for pictures that do not exist.',
  },
  'Laurence Sterne': {
    years: '1713–1768',
    bio: 'An Anglican vicar in Yorkshire who wrote a novel about nothing and became a celebrity in London. He had tuberculosis while writing and used it as material.',
  },
  'Lewis Carroll': {
    years: '1832–1898',
    bio: 'Charles Dodgson, a mathematics lecturer at Oxford, wrote the Alice books for the daughters of a colleague and published them under a pen name. He was also a photographer, an inventor of word games, and a man with a complicated reputation.',
  },
  'M. G. Lewis': {
    years: '1775–1818',
    bio: 'Wrote The Monk at nineteen, was called obscene by his own father, and spent the rest of his life as a landowner and, briefly, a Member of Parliament. He was known as “Monk” Lewis for good reason.',
  },
  'Mary Shelley': {
    years: '1797–1851',
    bio: 'Daughter of two political writers, wife of a poet, and the author of a novel she began at eighteen during a wet summer in Geneva. After Shelley drowned she edited his poems and supported the household by her pen.',
  },
  'Maurice Leblanc': {
    years: '1864–1941',
    bio: 'A French writer of detective fiction who invented Arsène Lupin at the request of a magazine editor who wanted a French answer to Sherlock Holmes. He wrote twenty-eight books about him.',
  },
  'Plutarch': {
    years: 'c. 46–119',
    bio: 'A Greek priest at Delphi who wrote biographies of Roman and Greek statesmen, paired to show character rather than chronology. He was read by Montaigne, Shakespeare and every schoolroom since.',
  },
  'Prosper Mérimée': {
    years: '1803–1870',
    bio: 'A French inspector of historic monuments who wrote precise, cold short stories on the side. He knew Spain, Corsica and the bullring, and described them without sentiment.',
  },
  'R. Austin Freeman': {
    years: '1862–1943',
    bio: 'A colonial surgeon who turned to detective fiction and invented the inverted mystery: the reader sees the crime, and the interest is in how the scientist proves it. He was one of the first to make forensic procedure the plot.',
  },
  'Richard Wagner': {
    years: '1813–1883',
    bio: 'Composer, librettist, polemicist, and a man who spent most of his life in debt or in exile. He built a theatre for his own works and wrote an autobiography that is as unreliable as it is revealing.',
  },
  'Robert Green Ingersoll': {
    years: '1833–1899',
    bio: 'An American lawyer and orator who lectured against religion to enormous audiences and defended the accused for free. He was the most popular speaker in the country and is now almost unread.',
  },
  'Ryūnosuke Akutagawa': {
    years: '1892–1927',
    bio: 'A Japanese writer who rewrote classical tales with modern psychology, wrote over a hundred and fifty stories in fifteen years, and killed himself at thirty-five.',
  },
  'Suetonius': {
    years: 'c. 69–122',
    bio: 'A Roman equestrian who worked in the imperial archives and was dismissed for rudeness to the empress. His biographies are organised by category rather than chronology, which makes them gossip of very high quality.',
  },
  'Thomas De Quincey': {
    years: '1785–1859',
    bio: 'An English essayist who ran away from school, lived on the streets in London, and then took opium for fifty years. He wrote the first great piece of drug literature and spent the rest of his life revising it.',
  },
  'Thomas More': {
    years: '1478–1535',
    bio: 'Lawyer, diplomat, and Lord Chancellor, executed for refusing to accept Henry VIII’s supremacy over the Church. He wrote Utopia in Latin for a European audience and meant the joke to be understood.',
  },
  'Thornton Wilder': {
    years: '1897–1975',
    bio: 'American novelist and playwright who wrote Our Town and The Bridge of San Luis Rey, and spent his career arguing with the conventions of both forms. He was also a teacher and a translator of classical drama.',
  },
  'Vatsyayana': {
    years: 'c. 3rd century',
    bio: 'Almost nothing is known beyond the attribution. The Kama Sutra is a compilation of earlier material on the household and on pleasure, written for a readership with leisure and servants.',
  },
  'Vitruvius Pollio': {
    years: 'c. 80–15 BC',
    bio: 'A Roman military engineer who served under Caesar and wrote the only architectural treatise to survive antiquity. He dedicated it to Augustus and complained, in the preface, about being overlooked.',
  },
  'Walter Scott': {
    years: '1771–1832',
    bio: 'A Scottish lawyer and poet who turned to novels at forty-three and invented the historical novel. He published anonymously for years, ran a printing business into ruin, and wrote to pay off debts he did not legally owe.',
  },
  'Washington Irving': {
    years: '1783–1859',
    bio: 'The first American writer to make a living from letters, and the first to be read in Europe on equal terms. He wrote the Sketch Book in England, and the Hudson Valley stories came out of homesickness.',
  },
  'William Blake': {
    years: '1757–1827',
    bio: 'Engraver, poet and visionary who printed his own books and sold almost none of them. He was considered mad in his lifetime and is now the most quoted English poet after Shakespeare.',
  },
  'William Makepeace Thackeray': {
    years: '1811–1863',
    bio: 'Born in Calcutta, educated at Charterhouse, and ruined by bad investments before he turned to writing. He was Dickens’s great rival and the more sceptical of the two.',
  },
  'Xenophon': {
    years: 'c. 430–354 BC',
    bio: 'An Athenian cavalry officer who served as a mercenary, led a stranded army out of Persia, and wrote history, biography and practical manuals. He was a student of Socrates and nothing like Plato.',
  },
  'The OmniShelf project': {
    years: '2023–',
    bio: 'The small group that maintains the reader. No company, no funding model, no roadmap set by a business — which is why the app has no advertising and nothing to sell.',
  },
};
