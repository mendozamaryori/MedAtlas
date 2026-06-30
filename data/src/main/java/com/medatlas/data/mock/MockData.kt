package com.medatlas.data.mock

import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.Lesson
import com.medatlas.domain.model.Question
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress

object MockData {
    val demoUser = User("mock-001", "María García", "maria@universidad.edu", "Medicina", "4to")

    // Portadas de curso servidas por picsum.photos (CDN rápido y fiable).
    private fun cover(seed: String) = "https://picsum.photos/seed/$seed/800/450"

    // Imágenes generadas e incluidas localmente en la app (carga instantánea, sin internet).
    // Están en app/src/main/assets/anatomy/ y Coil las lee con el esquema file:///android_asset/.
    private fun asset(name: String) = "file:///android_asset/anatomy/$name"

    val anatomyModels = listOf(
        AnatomyModel("m1", "Sistema Óseo", "SKELETAL", "mock://skeletal.glb", "Esqueleto humano", listOf("Cráneo", "Fémur"), listOf(asset("skeleton_front.png"), asset("skeleton_side.png"), asset("skeleton_back.png"))),
        AnatomyModel("m2", "Sistema Muscular", "MUSCULAR", "mock://muscular.glb", "Músculos del cuerpo", listOf("Bíceps", "Cuádriceps"), listOf(asset("muscular_front.png"), asset("muscular_arm.png"))),
        AnatomyModel("m3", "Sistema Nervioso", "NERVOUS", "mock://nervous.glb", "Cerebro y nervios", listOf("Nervio radial", "Cerebro"), listOf(asset("brain_front.png"), asset("brain_side.png"), asset("brain_top.png"))),
        AnatomyModel("m4", "Corazón", "CARDIOVASCULAR", "mock://heart.glb", "Corazón y válvulas", listOf("Aorta", "Ventrículo"), listOf(asset("heart_front.png"), asset("heart_side.png"), asset("heart_back.png"))),
        AnatomyModel("m5", "Pulmones", "RESPIRATORY", "mock://lungs.glb", "Árbol bronquial", listOf("Lóbulo superior"), listOf(asset("lungs_front.png"), asset("lungs_side.png"))),
        AnatomyModel("m6", "Cráneo", "SKELETAL", "mock://skull.glb", "Huesos de la cabeza", listOf("Frontal", "Occipital", "Esfenoides"), listOf(asset("skull_front.png"), asset("skull_threequarter.png"), asset("skull_side.png"))),
        AnatomyModel("m7", "Célula y tejidos", "HISTOLOGY", "mock://cell.glb", "Histología microscópica", listOf("Epitelio", "Tejido conectivo"), listOf(asset("cell_1.png"), asset("cell_2.png"))),
        AnatomyModel("m8", "Riñón", "URINARY", "mock://kidney.glb", "Sistema urinario", listOf("Corteza", "Nefrona"), listOf(asset("kidney_front.png"), asset("kidney_section.png"))),
    )

    val courses = listOf(
        Course(
            id = "c1",
            title = "Anatomía Humana I",
            description = "Introducción al cuerpo humano: generalidades, sistema óseo y muscular.",
            teacher = "Dr. Mendoza",
            progressPercent = 65,
            category = "Generalidades",
            durationHours = 12,
            lessonCount = 3,
            imageUrl = cover("curso-anatomia1"),
        ),
        Course(
            id = "c2",
            title = "Neuroanatomía",
            description = "Estructura y función del sistema nervioso central y periférico.",
            teacher = "Dra. Pérez",
            progressPercent = 30,
            category = "Neurología",
            durationHours = 8,
            lessonCount = 2,
            imageUrl = cover("curso-neuro"),
        ),
        Course(
            id = "c3",
            title = "Anatomía del Cráneo",
            description = "Estudio detallado de los huesos craneales, suturas, fosas y su relevancia clínica.",
            teacher = "Dr. Mendoza",
            progressPercent = 0,
            category = "Osteología",
            durationHours = 6,
            lessonCount = 3,
            imageUrl = cover("curso-craneo"),
        ),
        Course(
            id = "c4",
            title = "Sistema Cardiovascular",
            description = "Corazón, grandes vasos y circulación sanguínea: anatomía y función.",
            teacher = "Dra. Rivas",
            progressPercent = 15,
            category = "Cardiología",
            durationHours = 10,
            lessonCount = 3,
            imageUrl = cover("curso-cardio"),
        ),
        Course(
            id = "c5",
            title = "Sistema Respiratorio",
            description = "Vías aéreas, pulmones y mecánica de la respiración.",
            teacher = "Dr. Salazar",
            progressPercent = 0,
            category = "Neumología",
            durationHours = 7,
            lessonCount = 2,
            imageUrl = cover("curso-respiratorio"),
        ),
        Course(
            id = "c6",
            title = "Anatomía del Aparato Digestivo",
            description = "Tracto gastrointestinal y órganos anexos: del esófago al recto.",
            teacher = "Dra. Pérez",
            progressPercent = 0,
            category = "Gastroenterología",
            durationHours = 9,
            lessonCount = 2,
            imageUrl = cover("curso-digestivo"),
        ),
        Course(
            id = "c7",
            title = "Histología Básica",
            description = "Estudio microscópico de células y tejidos: epitelial, conectivo, muscular y nervioso.",
            teacher = "Dra. Romero",
            progressPercent = 0,
            category = "Histología",
            durationHours = 8,
            lessonCount = 2,
            imageUrl = cover("curso-histologia"),
        ),
        Course(
            id = "c8",
            title = "Embriología General",
            description = "Desarrollo desde la fecundación hasta la organogénesis y las hojas germinativas.",
            teacher = "Dr. Castro",
            progressPercent = 0,
            category = "Embriología",
            durationHours = 7,
            lessonCount = 2,
            imageUrl = cover("curso-embriologia"),
        ),
        Course(
            id = "c9",
            title = "Fisiología Humana I",
            description = "Homeostasis, membrana celular, potencial de acción y fisiología de sistemas.",
            teacher = "Dra. Pérez",
            progressPercent = 0,
            category = "Fisiología",
            durationHours = 11,
            lessonCount = 2,
            imageUrl = cover("curso-fisiologia"),
        ),
        Course(
            id = "c10",
            title = "Sistema Endocrino",
            description = "Glándulas, hormonas y su regulación: hipófisis, tiroides, suprarrenales y páncreas.",
            teacher = "Dr. Salazar",
            progressPercent = 0,
            category = "Endocrinología",
            durationHours = 6,
            lessonCount = 2,
            imageUrl = cover("curso-endocrino"),
        ),
        Course(
            id = "c11",
            title = "Sistema Urinario",
            description = "Riñones, vías urinarias y formación de la orina: anatomía y función renal.",
            teacher = "Dra. Rivas",
            progressPercent = 0,
            category = "Nefrología",
            durationHours = 6,
            lessonCount = 2,
            imageUrl = cover("curso-urinario"),
        ),
    )

    val lessons = listOf(
        Lesson("l1", "c1", "Introducción a la anatomía", "La anatomía es la ciencia que estudia la estructura del cuerpo humano y la relación entre sus partes. Se divide en anatomía macroscópica, que observa estructuras a simple vista, y microscópica (histología y citología), que requiere microscopio. Para describir el cuerpo se utiliza la posición anatómica de referencia: de pie, con la mirada al frente, los brazos a los lados y las palmas hacia adelante. A partir de ella se definen los planos (sagital, frontal y transversal) y los términos de relación como superior e inferior, anterior y posterior, medial y lateral, proximal y distal. El cuerpo se organiza en niveles de complejidad creciente: células, tejidos, órganos, sistemas y organismo. Dominar este lenguaje es la base para estudiar con precisión cualquier región y comunicarse correctamente en el ámbito clínico.", 1, 15, "m1"),
        Lesson("l2", "c1", "Sistema óseo", "El esqueleto humano adulto está formado por 206 huesos y constituye el armazón del cuerpo. Cumple funciones de soporte y forma, protección de órganos vitales (el cráneo protege el encéfalo y la caja torácica el corazón y los pulmones), movimiento al servir de palancas para los músculos, almacenamiento de minerales como calcio y fósforo, y hematopoyesis o producción de células sanguíneas en la médula ósea roja. Según su forma, los huesos se clasifican en largos (fémur), cortos (huesos del carpo), planos (esternón), irregulares (vértebras) y sesamoideos (rótula). El esqueleto se divide en axial (cráneo, columna vertebral y caja torácica) y apendicular (los miembros y sus cinturas). El tejido óseo está vivo y se remodela continuamente gracias a los osteoblastos, que forman hueso, y los osteoclastos, que lo reabsorben.", 2, 20, "m1"),
        Lesson("l3", "c1", "Sistema muscular", "Los músculos son los órganos responsables del movimiento y generan fuerza mediante la contracción de sus fibras. Existen tres tipos: el músculo esquelético, estriado y voluntario, que se inserta en los huesos mediante tendones y permite el movimiento corporal; el músculo liso, involuntario, presente en las paredes de las vísceras y los vasos sanguíneos; y el músculo cardíaco, estriado pero involuntario y exclusivo del corazón. La unidad funcional de la contracción es el sarcómero, donde los filamentos de actina y miosina se deslizan entre sí. Los músculos esqueléticos trabajan en grupos coordinados: el agonista realiza el movimiento, el antagonista se opone y los sinergistas estabilizan. Además del movimiento, contribuyen a mantener la postura y a producir gran parte del calor corporal.", 3, 20, "m2"),
        Lesson("l4", "c2", "El sistema nervioso", "El sistema nervioso es la red de control y comunicación del organismo: recibe información del entorno y del interior del cuerpo, la procesa y genera respuestas. Anatómicamente se divide en sistema nervioso central (SNC), formado por el encéfalo y la médula espinal, y sistema nervioso periférico (SNP), que comprende los nervios craneales y espinales junto con los ganglios. Funcionalmente, el SNP se subdivide en somático, que controla de forma voluntaria el músculo esquelético, y autónomo, que regula de manera involuntaria las vísceras y que a su vez tiene una rama simpática y otra parasimpática. La unidad funcional es la neurona, que conduce impulsos eléctricos y se apoya en las células de la glía. La comunicación entre neuronas ocurre en la sinapsis mediante neurotransmisores.", 1, 18, "m3"),
        Lesson("l5", "c2", "El encéfalo", "El encéfalo es la porción del SNC alojada y protegida dentro del cráneo, y comprende el cerebro, el cerebelo y el tronco encefálico. El cerebro, la parte más voluminosa, se divide en dos hemisferios cuya corteza se organiza en cuatro lóbulos: frontal (movimiento, razonamiento y lenguaje), parietal (sensibilidad), temporal (audición y memoria) y occipital (visión). El cerebelo, situado en la parte posterior e inferior, coordina el movimiento, el equilibrio y el tono muscular. El tronco encefálico, formado por mesencéfalo, protuberancia y bulbo raquídeo, conecta el encéfalo con la médula espinal y controla funciones vitales automáticas como la respiración y la frecuencia cardíaca. Todo el encéfalo está envuelto por las meninges y bañado por el líquido cefalorraquídeo, que lo amortigua y nutre.", 2, 22, "m3"),

        // Curso c3 — Anatomía del Cráneo
        Lesson("l6", "c3", "Introducción al cráneo", "El cráneo es el conjunto óseo que forma el esqueleto de la cabeza; protege el encéfalo y los órganos de los sentidos y da soporte a la cara. Se compone de 22 huesos: 8 craneales y 14 faciales, unidos por articulaciones inmóviles llamadas suturas, con la única excepción de la mandíbula, que es móvil y se articula en la articulación temporomandibular. En el recién nacido, algunas zonas todavía no están osificadas y forman las fontanelas, que permiten el crecimiento del cráneo y facilitan el paso por el canal del parto. El estudio del cráneo es fundamental porque en él se alojan estructuras esenciales y porque presenta numerosos orificios o forámenes por donde transcurren nervios y vasos sanguíneos importantes.", 1, 18, "m6"),
        Lesson("l7", "c3", "Neurocráneo y viscerocráneo", "El cráneo se divide en dos grandes componentes. El neurocráneo es la caja ósea que aloja y protege el encéfalo; presenta una porción superior o bóveda, llamada calvaria, y una base sobre la que descansa el encéfalo, dividida en tres fosas: anterior, media y posterior. El viscerocráneo o esqueleto facial forma las órbitas, la cavidad nasal, el paladar y los maxilares, dando forma al rostro. Los huesos del cráneo se unen mediante suturas como la coronal, la sagital y la lambdoidea. Esta organización permite combinar tres funciones esenciales: la protección del encéfalo, el soporte de los órganos de los sentidos y las bases óseas para la masticación, la respiración y la fonación.", 2, 22, "m6"),
        Lesson("l8", "c3", "Huesos y relevancia clínica", "Entre los huesos del cráneo destacan el frontal, los parietales, el occipital (que presenta el foramen magno, por donde la médula espinal se continúa con el bulbo raquídeo), los temporales (que alojan el oído), el esfenoides (con la silla turca que contiene la hipófisis) y el etmoides. En la cara sobresalen los maxilares, los cigomáticos, los huesos nasales y la mandíbula. Clínicamente, conocer el cráneo es esencial para interpretar fracturas de la bóveda y de la base, planificar abordajes neuroquirúrgicos, evaluar traumatismos craneoencefálicos y comprender la patología de la hipófisis. Los forámenes de la base son referencias clave, ya que por ellos pasan los nervios craneales y vasos de gran importancia.", 3, 20, "m6"),

        // Curso c4 — Sistema Cardiovascular
        Lesson("l9", "c4", "El corazón", "El corazón es un órgano muscular hueco, del tamaño aproximado de un puño, situado en el mediastino medio, entre los pulmones y por detrás del esternón. Su pared está formada por tres capas: el endocardio interno, el miocardio muscular (la más gruesa) y el pericardio que lo envuelve. Posee cuatro cavidades: dos aurículas superiores que reciben sangre y dos ventrículos inferiores que la expulsan. El lado derecho maneja sangre desoxigenada y el izquierdo sangre oxigenada, separados por los tabiques interauricular e interventricular. Su función es bombear sangre de forma rítmica y continua hacia los circuitos pulmonar y sistémico, impulsado por un sistema de conducción eléctrica propio que se origina en el nódulo sinusal, el marcapasos natural del corazón.", 1, 20, "m4"),
        Lesson("l10", "c4", "Válvulas y circulación", "Las válvulas cardíacas garantizan que la sangre circule en una sola dirección. Las válvulas auriculoventriculares separan las aurículas de los ventrículos: la tricúspide en el lado derecho y la mitral o bicúspide en el izquierdo. Las válvulas semilunares controlan la salida de los ventrículos: la pulmonar hacia la arteria pulmonar y la aórtica hacia la aorta. El ciclo cardíaco alterna la sístole, que es la contracción y la eyección de sangre, con la diástole, que es la relajación y el llenado. En la circulación menor o pulmonar, la sangre viaja del corazón a los pulmones para oxigenarse; en la circulación mayor o sistémica, la sangre oxigenada se distribuye por todo el cuerpo y regresa desoxigenada al corazón.", 2, 22, "m4"),
        Lesson("l11", "c4", "Grandes vasos", "Los grandes vasos son las arterias y venas de mayor calibre conectadas directamente con el corazón. La aorta nace del ventrículo izquierdo y es la principal arteria del cuerpo: distribuye sangre oxigenada a través de numerosas ramas. La arteria pulmonar sale del ventrículo derecho y lleva sangre desoxigenada hacia los pulmones, siendo la única arteria del cuerpo que transporta sangre pobre en oxígeno. Las venas cavas superior e inferior devuelven la sangre desoxigenada de todo el cuerpo a la aurícula derecha, mientras que las venas pulmonares traen sangre oxigenada desde los pulmones a la aurícula izquierda. Las arterias coronarias, que son las primeras ramas de la aorta, se encargan de irrigar el propio músculo cardíaco.", 3, 18, "m4"),

        // Curso c5 — Sistema Respiratorio
        Lesson("l12", "c5", "Vías respiratorias", "El sistema respiratorio se encarga del intercambio de gases entre el aire y la sangre. El aire entra por las fosas nasales, donde se calienta, humedece y filtra, y continúa por la faringe, que es una vía común con el aparato digestivo, y por la laringe, que además interviene en la fonación. Luego desciende por la tráquea, que se bifurca en dos bronquios principales; estos se ramifican de forma progresiva en bronquios menores y bronquiolos, constituyendo el árbol bronquial. Las vías terminan en los alvéolos, diminutos sacos rodeados de capilares donde ocurre el intercambio gaseoso: el oxígeno pasa a la sangre y el dióxido de carbono se elimina. Se distinguen así las vías de conducción, que transportan el aire, y la zona de intercambio, formada por los alvéolos.", 1, 18, "m5"),
        Lesson("l13", "c5", "Pulmones y mecánica respiratoria", "Los pulmones son dos órganos esponjosos situados en la cavidad torácica y recubiertos por una membrana doble llamada pleura. El pulmón derecho tiene tres lóbulos y el izquierdo solo dos, dejando espacio para el corazón. La respiración es un proceso mecánico que depende de los cambios de presión y volumen dentro del tórax. En la inspiración, el diafragma y los músculos intercostales externos se contraen, aumentan el volumen torácico y el aire entra; en la espiración, que en reposo es pasiva, estos músculos se relajan y el aire sale. El diafragma es el principal músculo de la respiración. El control de la frecuencia respiratoria reside en el centro respiratorio del tronco encefálico, que responde sobre todo a los niveles de dióxido de carbono en la sangre.", 2, 20, "m5"),

        // Curso c6 — Aparato Digestivo
        Lesson("l14", "c6", "Tracto gastrointestinal", "El aparato digestivo transforma los alimentos en nutrientes que el cuerpo puede absorber y aprovechar. El tracto gastrointestinal es un tubo continuo que va de la boca al ano e incluye la boca, la faringe, el esófago, el estómago, el intestino delgado y el intestino grueso. En la boca comienzan la digestión mecánica, por la masticación, y la química, por la saliva. El esófago conduce el bolo alimenticio hasta el estómago, donde el jugo gástrico ácido lo transforma en una papilla llamada quimo. El intestino delgado, formado por duodeno, yeyuno e íleon, es el principal sitio de digestión y absorción de nutrientes gracias a sus vellosidades. El intestino grueso, que comprende ciego, colon y recto, absorbe agua y electrolitos y forma las heces. Todo el tubo avanza el contenido mediante movimientos peristálticos.", 1, 20, "m1"),
        Lesson("l15", "c6", "Órganos anexos", "Los órganos anexos del aparato digestivo no forman parte del tubo, pero vierten en él secreciones indispensables para la digestión. El hígado es la glándula más grande del cuerpo: produce la bilis, que emulsiona las grasas, y cumple además funciones metabólicas, de almacenamiento de nutrientes y de detoxificación de sustancias. La vesícula biliar almacena y concentra la bilis para liberarla en el duodeno cuando llegan las grasas. El páncreas tiene una doble función: la exocrina, al secretar enzimas digestivas que degradan proteínas, grasas y carbohidratos hacia el duodeno, y la endocrina, al producir insulina y glucagón para regular la glucemia. Las glándulas salivales, situadas en la boca, inician la digestión y facilitan la formación del bolo.", 2, 18, "m1"),

        // Curso c7 — Histología Básica
        Lesson("l16", "c7", "La célula", "La célula es la unidad estructural y funcional básica de todos los seres vivos. La célula humana es eucariota: posee un núcleo definido que contiene el ADN organizado en cromosomas. Está delimitada por la membrana plasmática, una bicapa lipídica que regula el intercambio de sustancias con el exterior. En su interior, el citoplasma alberga los organelos: las mitocondrias producen energía en forma de ATP, el retículo endoplásmico rugoso sintetiza proteínas y el liso fabrica lípidos, el aparato de Golgi procesa y empaqueta las moléculas, los lisosomas digieren material y los ribosomas elaboran proteínas. El estudio microscópico de la célula se facilita con tinciones como la hematoxilina-eosina, que tiñen el núcleo de azul y el citoplasma de rosa, permitiendo diferenciar sus componentes.", 1, 20, "m7"),
        Lesson("l17", "c7", "Los cuatro tejidos básicos", "Un tejido es un conjunto de células similares que cumplen una función común. El cuerpo humano se construye a partir de cuatro tejidos fundamentales. El tejido epitelial recubre superficies, reviste cavidades y forma glándulas; se caracteriza por tener células muy unidas entre sí y escasa matriz. El tejido conectivo da sostén y une estructuras; es muy variado e incluye el tejido adiposo, el cartílago, el hueso e incluso la sangre, y posee abundante matriz extracelular. El tejido muscular está formado por células contráctiles especializadas en generar movimiento. El tejido nervioso, compuesto por neuronas y células de la glía, recibe, conduce y procesa los impulsos. La combinación organizada de estos cuatro tejidos da origen a todos los órganos del cuerpo.", 2, 22, "m7"),

        // Curso c8 — Embriología General
        Lesson("l18", "c8", "Fecundación y primera semana", "La embriología estudia el desarrollo del individuo desde la fecundación hasta el nacimiento. La fecundación ocurre habitualmente en la trompa uterina, cuando un espermatozoide se une al ovocito y forma el cigoto, una única célula que ya posee la dotación cromosómica completa. El cigoto comienza a dividirse mediante un proceso llamado segmentación, dando lugar a una masa compacta de células conocida como mórula. Hacia el cuarto o quinto día se forma el blastocisto, que presenta una cavidad y dos grupos celulares: el embrioblasto, que originará el embrión, y el trofoblasto, que contribuirá a formar la placenta. Al final de la primera semana, el blastocisto se implanta en el endometrio del útero, iniciando así la gestación.", 1, 20, "m7"),
        Lesson("l19", "c8", "Hojas germinativas", "Durante la tercera semana ocurre la gastrulación, un proceso clave que transforma el disco embrionario en tres capas u hojas germinativas, a partir de las cuales se forman todos los tejidos y órganos del cuerpo. El ectodermo, la capa más externa, da origen a la epidermis y a todo el sistema nervioso. El mesodermo, la capa intermedia, forma los músculos, los huesos, el sistema cardiovascular, los riñones y las gónadas. El endodermo, la capa más interna, origina el revestimiento del tubo digestivo y del aparato respiratorio, así como glándulas como el hígado y el páncreas. Este periodo de organogénesis es especialmente sensible a agentes externos, llamados teratógenos, que pueden provocar malformaciones congénitas.", 2, 22, "m7"),

        // Curso c9 — Fisiología Humana I
        Lesson("l20", "c9", "Homeostasis", "La fisiología estudia el funcionamiento del cuerpo, y su concepto central es la homeostasis: el mantenimiento de un medio interno estable a pesar de los cambios del entorno. Variables como la temperatura, el pH, la glucemia y la concentración de iones deben conservarse dentro de rangos estrechos para que las células funcionen correctamente. Esto se logra mediante sistemas de control formados por tres elementos: un receptor que detecta el cambio, un centro de control que lo procesa y un efector que ejecuta la respuesta. El mecanismo más frecuente es la retroalimentación negativa, que contrarresta la desviación y devuelve la variable a su valor normal, como sucede al regular la temperatura corporal. La retroalimentación positiva, mucho menos común, amplifica la respuesta, como ocurre durante el parto.", 1, 22, "m3"),
        Lesson("l21", "c9", "Potencial de acción", "El potencial de acción es la señal eléctrica con la que se comunican las neuronas y las células musculares. En reposo, la membrana mantiene una diferencia de carga, llamada potencial de reposo, gracias a la distribución desigual de iones y a la bomba de sodio y potasio. Cuando un estímulo alcanza un valor umbral, se abren los canales de sodio y este ion entra rápidamente a la célula, produciendo la despolarización. Inmediatamente después, la salida de potasio genera la repolarización, que devuelve la membrana a su estado inicial, a veces con una breve hiperpolarización. El impulso se propaga a lo largo del axón sin perder intensidad, cumpliendo la ley del todo o nada, y en las fibras con mielina viaja mucho más rápido al saltar entre los nódulos de Ranvier.", 2, 24, "m3"),

        // Curso c10 — Sistema Endocrino
        Lesson("l22", "c10", "Glándulas y hormonas", "El sistema endocrino regula y coordina las funciones del organismo mediante mensajeros químicos llamados hormonas, que se vierten directamente a la sangre y actúan sobre células diana que poseen receptores específicos. A diferencia del sistema nervioso, su acción es más lenta pero también más prolongada. Las principales glándulas endocrinas son la hipófisis, la tiroides, las paratiroides, las suprarrenales, el páncreas endocrino y las gónadas, es decir, los ovarios y los testículos. Las hormonas controlan procesos tan diversos como el crecimiento, el metabolismo, la reproducción, la respuesta al estrés y el equilibrio de líquidos y electrolitos. Su secreción se ajusta con gran precisión mediante mecanismos de retroalimentación que evitan tanto el exceso como el déficit hormonal.", 1, 20, "m3"),
        Lesson("l23", "c10", "Eje hipotálamo-hipófisis", "El eje hipotálamo-hipófisis es el centro de mando del sistema endocrino. El hipotálamo, situado en el encéfalo, integra señales nerviosas y hormonales y libera factores que estimulan o inhiben a la hipófisis. La hipófisis o glándula pituitaria, alojada en la silla turca del hueso esfenoides, tiene un lóbulo anterior, la adenohipófisis, y uno posterior, la neurohipófisis. La adenohipófisis secreta hormonas tróficas que regulan otras glándulas: la TSH actúa sobre la tiroides, la ACTH sobre las suprarrenales, y la FSH y la LH sobre las gónadas; además libera hormona del crecimiento y prolactina. Todo el sistema se autorregula mediante retroalimentación negativa: cuando la hormona final aumenta en sangre, frena la liberación del hipotálamo y de la hipófisis.", 2, 20, "m3"),

        // Curso c11 — Sistema Urinario
        Lesson("l24", "c11", "El riñón", "Los riñones son dos órganos con forma de frijol situados en la región posterior del abdomen, a ambos lados de la columna vertebral. Filtran la sangre para eliminar los desechos y el exceso de agua, regulan el equilibrio de líquidos, electrolitos y el pH, controlan la presión arterial y participan en la producción de glóbulos rojos mediante la hormona eritropoyetina. En un corte del riñón se distinguen la corteza, más externa, y la médula, más interna y organizada en pirámides. La unidad funcional del riñón es la nefrona, de la que cada riñón posee alrededor de un millón; está formada por el corpúsculo renal, que comprende el glomérulo y la cápsula de Bowman, y por un sistema de túbulos donde la sangre se filtra, se reabsorbe lo útil y se secretan los desechos.", 1, 20, "m8"),
        Lesson("l25", "c11", "Formación de la orina", "La orina se forma en la nefrona mediante tres procesos consecutivos. El primero es la filtración glomerular: en el glomérulo, la presión de la sangre fuerza el paso de agua y pequeñas moléculas hacia la cápsula de Bowman, formando el filtrado, mientras que las células y las proteínas permanecen en la sangre. El segundo es la reabsorción tubular: a lo largo de los túbulos se recuperan hacia la sangre sustancias útiles como la glucosa, los aminoácidos, gran parte del agua y diversos iones. El tercero es la secreción tubular: se añaden al filtrado desechos adicionales y se ajusta el pH del organismo. La orina resultante recorre los uréteres hasta la vejiga, donde se almacena, y finalmente se elimina al exterior por la uretra durante la micción.", 2, 20, "m8"),
    )

    val questions = listOf(
        Question("q1", "c1", "¿Cuántos huesos tiene el esqueleto humano adulto?", listOf("206", "300", "150", "270"), 0, "El adulto tiene 206 huesos; el recién nacido tiene cerca de 300 que se fusionan con el desarrollo."),
        Question("q2", "c1", "¿Qué tipo de músculo es voluntario?", listOf("Liso", "Cardíaco", "Esquelético", "Ninguno"), 2, "El músculo esquelético es de control voluntario y se inserta en los huesos."),
        Question("q3", "c1", "¿Cuál es el hueso más largo del cuerpo?", listOf("Húmero", "Fémur", "Tibia", "Radio"), 1, "El fémur, en el muslo, es el hueso más largo y fuerte del cuerpo."),
        Question("q4", "c2", "¿Qué estructuras forman el sistema nervioso central?", listOf("Nervios craneales", "Encéfalo y médula espinal", "Plexos", "Ganglios"), 1, "El SNC está formado por el encéfalo y la médula espinal."),
        Question("q5", "c2", "¿Qué lóbulo cerebral procesa la visión?", listOf("Frontal", "Temporal", "Parietal", "Occipital"), 3, "El lóbulo occipital, en la parte posterior, contiene la corteza visual."),

        // Curso c3 — Cráneo
        Question("q6", "c3", "¿Cuántos huesos forman el cráneo humano adulto?", listOf("18", "22", "26", "30"), 1, "El cráneo tiene 22 huesos: 8 craneales y 14 faciales."),
        Question("q7", "c3", "¿Cuál es el único hueso móvil del cráneo?", listOf("Maxilar", "Cigomático", "Mandíbula", "Vómer"), 2, "La mandíbula es el único hueso móvil; se articula en la articulación temporomandibular."),
        Question("q8", "c3", "¿Qué hueso contiene el foramen magno?", listOf("Frontal", "Occipital", "Esfenoides", "Temporal"), 1, "El foramen magno está en el occipital y permite el paso del tronco encefálico."),
        Question("q9", "c3", "¿Qué hueso alberga la silla turca donde se asienta la hipófisis?", listOf("Etmoides", "Esfenoides", "Parietal", "Occipital"), 1, "La silla turca es una depresión del esfenoides que aloja la hipófisis."),

        // Curso c4 — Cardiovascular
        Question("q10", "c4", "¿Cuántas cavidades tiene el corazón?", listOf("2", "3", "4", "5"), 2, "El corazón tiene 4 cavidades: dos aurículas y dos ventrículos."),
        Question("q11", "c4", "¿Qué válvula separa la aurícula izquierda del ventrículo izquierdo?", listOf("Tricúspide", "Mitral", "Aórtica", "Pulmonar"), 1, "La válvula mitral (bicúspide) separa la aurícula y el ventrículo izquierdos."),
        Question("q12", "c4", "¿Qué arteria sale del ventrículo izquierdo?", listOf("Pulmonar", "Aorta", "Cava", "Coronaria"), 1, "La aorta nace del ventrículo izquierdo y distribuye sangre oxigenada."),

        // Curso c5 — Respiratorio
        Question("q13", "c5", "¿Dónde ocurre el intercambio gaseoso?", listOf("Bronquios", "Tráquea", "Alvéolos", "Laringe"), 2, "El intercambio de O2/CO2 ocurre en los alvéolos pulmonares."),
        Question("q14", "c5", "¿Cuántos lóbulos tiene el pulmón derecho?", listOf("1", "2", "3", "4"), 2, "El pulmón derecho tiene 3 lóbulos; el izquierdo, 2."),
        Question("q15", "c5", "¿Cuál es el principal músculo de la respiración?", listOf("Diafragma", "Pectoral", "Intercostal interno", "Recto abdominal"), 0, "El diafragma es el principal músculo inspiratorio."),

        // Curso c6 — Digestivo
        Question("q16", "c6", "¿Qué órgano produce la bilis?", listOf("Páncreas", "Hígado", "Estómago", "Bazo"), 1, "El hígado produce la bilis, que se almacena en la vesícula biliar."),
        Question("q17", "c6", "¿Cuál es la primera porción del intestino delgado?", listOf("Yeyuno", "Íleon", "Duodeno", "Ciego"), 2, "El duodeno es la primera porción del intestino delgado."),

        // Curso c7 — Histología
        Question("q18", "c7", "¿Cuál es la unidad estructural de los seres vivos?", listOf("El tejido", "La célula", "El órgano", "El átomo"), 1, "La célula es la unidad estructural y funcional básica."),
        Question("q19", "c7", "¿Cuántos tejidos básicos existen?", listOf("2", "3", "4", "5"), 2, "Son cuatro: epitelial, conectivo, muscular y nervioso."),
        Question("q20", "c7", "¿Qué tejido recubre superficies y forma glándulas?", listOf("Conectivo", "Epitelial", "Muscular", "Nervioso"), 1, "El tejido epitelial recubre superficies y forma glándulas."),

        // Curso c8 — Embriología
        Question("q21", "c8", "¿Qué célula resulta de la fecundación?", listOf("Mórula", "Blastocisto", "Cigoto", "Gástrula"), 2, "La unión del óvulo y el espermatozoide forma el cigoto."),
        Question("q22", "c8", "¿De qué hoja germinativa deriva el sistema nervioso?", listOf("Ectodermo", "Mesodermo", "Endodermo", "Trofoblasto"), 0, "El sistema nervioso y la piel derivan del ectodermo."),

        // Curso c9 — Fisiología
        Question("q23", "c9", "¿Qué mantiene la homeostasis principalmente?", listOf("Retroalimentación positiva", "Retroalimentación negativa", "Difusión simple", "Apoptosis"), 1, "La retroalimentación negativa corrige las desviaciones y mantiene la estabilidad."),
        Question("q24", "c9", "¿Qué ion entra en la despolarización del potencial de acción?", listOf("Potasio (K+)", "Calcio (Ca2+)", "Sodio (Na+)", "Cloro (Cl-)"), 2, "La despolarización se debe a la entrada de sodio (Na+)."),

        // Curso c10 — Endocrino
        Question("q25", "c10", "¿Qué glándula regula a las demás y depende del hipotálamo?", listOf("Tiroides", "Hipófisis", "Suprarrenal", "Páncreas"), 1, "La hipófisis es la glándula maestra, controlada por el hipotálamo."),
        Question("q26", "c10", "¿Qué hormona hipofisaria estimula la tiroides?", listOf("ACTH", "FSH", "TSH", "LH"), 2, "La TSH (tirotropina) estimula la glándula tiroides."),

        // Curso c11 — Urinario
        Question("q27", "c11", "¿Cuál es la unidad funcional del riñón?", listOf("El glomérulo", "La nefrona", "El uréter", "La pelvis renal"), 1, "La nefrona es la unidad funcional del riñón."),
        Question("q28", "c11", "¿Cuál es el primer proceso en la formación de orina?", listOf("Reabsorción", "Secreción", "Filtración glomerular", "Excreción"), 2, "La formación de orina comienza con la filtración glomerular."),
    )

    val userProgress = UserProgress("mock-001", 1240, 7, 8.5, listOf("Primera semana", "Quiz perfecto"))

    val chatHistory = listOf(
        ChatMessage("1", "¿Dónde nace el nervio radial?", true, System.currentTimeMillis() - 60_000),
        ChatMessage("2", "Nace del plexo braquial (C5-T1).", false, System.currentTimeMillis() - 30_000),
    )
}
