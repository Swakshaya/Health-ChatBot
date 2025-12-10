import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/**
 * Improved User Login + Health Chatbot Console App
 *
 * Features:
 * - Data saved in users_data.txt as CSV: phone,name,age,gender,passwordHash
 * - Passwords saved as SHA-256 hash (not reversible)
 * - Registration with validation & duplicate-check
 * - Login with phone + password
 * - Health suggestions using simple else-if loop
 * - Robust input handling (no nextInt() issues)
 */
public class UserHealthApp {

    private static final String FILE_NAME = "users_data.txt";
    private static final Scanner sc = new Scanner(System.in);
    private static final Map<String, User> users = new HashMap<>(); // key = phone

    public static void main(String[] args) {
        ensureDataFile();
        loadUsersFromFile();

        printlnCentered("===== User Login System & Health Chatbot =====");

        mainMenuLoop();

        System.out.println("\nGoodbye! Stay healthy 🌿");
        sc.close();
    }

    // ---------------------- Main menu ----------------------
    private static void mainMenuLoop() {
        while (true) {
            System.out.println("\nMenu:");
            System.out.println("1. Register   (or type 'register')");
            System.out.println("2. Login      (or type 'login')");
            System.out.println("3. Delete account (or 'delete')");
            System.out.println("4. Exit       (or type 'exit')");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim().toLowerCase();

            if (choice.equals("1") || choice.equals("register")) {
                registerUser();
            } else if (choice.equals("2") || choice.equals("login")) {
                loginUser();
            } else if (choice.equals("3") || choice.equals("delete")) {
                deleteAccount();
            } else if (choice.equals("4") || choice.equals("exit")) {
                break;
            } else {
                System.out.println("Invalid option. Enter 1/register, 2/login, 3/delete or 4/exit.");
            }
        }
    }

    // ---------------------- Registration ----------------------
    private static void registerUser() {
        System.out.println("\n--- Register New User ---");

        String phone = promptNonEmpty("Phone number (10 digits): ");
        if (!phone.matches("\\d{10}")) {
            System.out.println("Phone must be exactly 10 digits. Registration cancelled.");
            return;
        }
        if (users.containsKey(phone)) {
            System.out.println("Phone already registered. Try logging in or use a different phone.");
            return;
        }

        String name = promptNonEmpty("Full name: ");
        String ageStr = promptNonEmpty("Age: ");
        if (!ageStr.matches("\\d{1,3}")) {
            System.out.println("Invalid age. Registration cancelled.");
            return;
        }
        String gender = promptNonEmpty("Gender (M/F/Other): ");

        String password = promptPassword("Choose a password (min 4 chars): ");
        if (password.length() < 4) {
            System.out.println("Password too short. Registration cancelled.");
            return;
        }

        String hashed = hashSHA256(password);

        User user = new User(phone, name, Integer.parseInt(ageStr), gender, hashed);
        users.put(phone, user);
        appendUserToFile(user);

        System.out.println("\nUser saved successfully! Welcome, " + name + "!");
    }

    // ---------------------- Login ----------------------
    private static void loginUser() {
        System.out.println("\n--- Login ---");
        String phone = promptNonEmpty("Phone number: ");
        String password = promptPassword("Password: ");

        User user = users.get(phone);
        if (user == null) {
            System.out.println("No user found with that phone.");
            return;
        }

        String hashed = hashSHA256(password);
        if (!user.passwordHash.equals(hashed)) {
            System.out.println("Incorrect password.");
            return;
        }

        System.out.println("\nLogin successful! Hello, " + user.name + " (" + user.age + " | " + user.gender + ")");
        healthChatbotLoop(user);
    }

    // ---------------------- Delete account ----------------------
    private static void deleteAccount() {
        System.out.println("\n--- Delete Account ---");
        String phone = promptNonEmpty("Phone number to delete: ");
        if (!users.containsKey(phone)) {
            System.out.println("User not found.");
            return;
        }
        String password = promptPassword("Enter password to confirm: ");
        User user = users.get(phone);
        if (!user.passwordHash.equals(hashSHA256(password))) {
            System.out.println("Password incorrect. Cannot delete.");
            return;
        }

        users.remove(phone);
        rewriteAllUsersToFile();
        System.out.println("Account deleted successfully.");
    }

    // ---------------------- Health chatbot (else-if) ----------------------
    private static void healthChatbotLoop(User user) {
        System.out.println("\nType a disease name to get suggestions.");
        System.out.println("Type 'exit' to logout.");

        while (true) {
            System.out.print("Enter disease: ");
            String disease = sc.nextLine().trim().toLowerCase();

            if (disease.equals("exit")) {
                System.out.println("Thank you for using Health Chatbot! Stay healthy 🌿");
                break;
            }

            System.out.println("\n--- Health Suggestions ---");

            if (disease.contains("fever")) {
                System.out.println("# Fever: Rest, hydration.\n# Tablet: Paracetamol.");
                System.out.println(" * Tip: Drink warm water and avoid cold drinks.");
                System.out.println(" > Monitor temperature every 4–6 hours.");
                System.out.println(" > Use lightweight clothing and keep room ventilated.");
                System.out.println(" > Avoid heavy meals; eat light soups.");
                System.out.println(" > See doctor if fever > 3 days or very high.");            
                } else if (disease.contains("cold")) {
                System.out.println("# Cold: Warm fluids, steam.\n# Tablet: Vitamin C / Antihistamines.");
                System.out.println(" * Tip: Take steam twice a day and avoid ice creams.");
                System.out.println(" > Keep nasal passages moist with saline drops.");
                System.out.println(" > Rest voice and avoid smoky places.");
                System.out.println(" > Use warm soups and honey for throat comfort.");
                System.out.println(" > Wash hands frequently to avoid spread.");
            } else if (disease.contains("headache")) {
                System.out.println("# Headache: Quiet rest, hydration.\n# Tablet: Paracetamol / Ibuprofen.");
                System.out.println(" * Tip: Avoid mobile screens and loud noise.");
                System.out.println(" > Check for dehydration—drink water.");
                System.out.println(" > Avoid strong perfumes and bright lights.");
                System.out.println(" > Practice gentle neck stretches.");
                System.out.println(" > If frequent, consult neurologist.");
            } else if (disease.contains("cough")) {
                System.out.println("# Cough: Warm water, honey.\n# Tablet: Cough syrup / Lozenges.");
                System.out.println(" * Tip: Avoid cold drinks and dusty areas.");
                System.out.println(" > Use honey and warm lemon drinks.");
                System.out.println(" > Keep indoor air humidified if dry.");
                System.out.println(" > Sleep with head elevated to reduce post-nasal drip.");
                System.out.println(" > Seek help if cough persists > 2 weeks.");
            } else if (disease.contains("stomach") || disease.contains("abdominal")) {
                System.out.println("# Stomach Pain: Light food, avoid spicy meals.\n# Tablet: Antacids.");
                System.out.println(" * Tip: Drink warm water and avoid fried foods.");
                System.out.println(" > Eat small, frequent meals.");
                System.out.println(" > Avoid dairy if it worsens symptoms.");
                System.out.println(" > Use warm compress on abdomen.");
                System.out.println(" > See doctor for severe or persistent pain.");
            } else if (disease.contains("diabetes")) {
                System.out.println("# Diabetes: Low-sugar diet, exercise.\n# Tablet: Metformin (doctor-prescribed).");
                System.out.println(" * Tip: Walk 30 minutes daily.");
                System.out.println(" > Monitor blood glucose daily as advised.");
                System.out.println(" > Avoid high-glycemic foods and sugary drinks.");
                System.out.println(" > Maintain regular meal times and portion control.");
                System.out.println(" > Keep medication and follow-up with endocrinologist.");
            } else if (disease.contains("bp") || disease.contains("blood pressure") || disease.contains("hypertension")) {
                System.out.println("# High BP: Reduce salt, manage stress.\n# Tablet: Amlodipine (doctor-prescribed).");
                System.out.println(" * Tip: Avoid pickles and packaged foods.");
                System.out.println(" > Monitor blood pressure at home regularly.");
                System.out.println(" > Cut down on caffeine and alcohol.");
                System.out.println(" > Practice relaxation techniques like deep breathing.");
                System.out.println(" > Maintain healthy weight and exercise moderately.");
            } else if (disease.contains("allergy")) {
                System.out.println("# Allergy: Avoid triggers.\n# Tablet: Antihistamines.");
                System.out.println(" * Tip: Keep surroundings dust-free.");
                System.out.println(" > Identify and avoid known allergens (dust, pollen).");
                System.out.println(" > Use air filters or keep windows closed during pollen season.");
                System.out.println(" > Bathe and change clothes after outdoor exposure.");
                System.out.println(" > Carry prescribed medication for sudden reactions.");
            } else if (disease.contains("asthma")) {
                System.out.println("# Asthma: Avoid smoke/dust.\n# Tablet: Inhalers (doctor-prescribed).");
                System.out.println(" * Tip: Always carry inhaler.");
                System.out.println(" > Learn and practice breathing exercises (e.g., pursed-lip).");
                System.out.println(" > Avoid known triggers and strong odors.");
                System.out.println(" > Keep inhaler and spacer cleaned and accessible.");
                System.out.println(" > Seek urgent care for breathing difficulty.");
            } else if (disease.contains("back pain")) {
                System.out.println("# Back Pain: Good posture, stretching.\n# Tablet: Ibuprofen.");
                System.out.println(" * Tip: Avoid lifting heavy objects.");
                System.out.println(" > Strengthen core muscles with light exercise.");
                System.out.println(" > Maintain proper sitting posture and use ergonomic chair.");
                System.out.println(" > Apply warm compress for muscle relaxation.");
                System.out.println(" > See physiotherapist for persistent pain.");
            } else if (disease.contains("eye") || disease.contains("eye irritation") || disease.contains("eyes")) {
                System.out.println("# Eye Irritation: Wash eyes, avoid rubbing.\n# Tablet: Eye drops (doctor-prescribed).");
                System.out.println(" * Tip: Take screen breaks every 20 minutes.");
                System.out.println(" > Blink frequently to reduce dryness.");
                System.out.println(" > Use protective eyewear in dusty/windy conditions.");
                System.out.println(" > Avoid using old or shared eye cosmetics.");
                System.out.println(" > Visit ophthalmologist for vision changes.");
            } else if (disease.contains("skin") || disease.contains("rash") || disease.contains("dermatitis")) {
                System.out.println("# Skin Rash: Keep clean, avoid scratching.\n# Tablet: Antihistamine / Ointment.");
                System.out.println(" * Tip: Keep skin dry and avoid sweat.");
                System.out.println(" > Use mild, fragrance-free cleansers.");
                System.out.println(" > Wear breathable cotton clothing.");
                System.out.println(" > Apply cool compress for itching relief.");
                System.out.println(" > See dermatologist for spreading or infected rash.");
            } else if (disease.contains("arthritis")) {
                System.out.println("# Arthritis: Gentle exercise, warm compress.\n# Tablet: Pain relievers.");
                System.out.println(" * Tip: Take short walks daily.");
                System.out.println(" > Maintain healthy weight to reduce joint stress.");
                System.out.println(" > Try low-impact exercises like swimming.");
                System.out.println(" > Use heat or cold packs as needed.");
                System.out.println(" > Consult rheumatologist for persistent swelling.");
            } else if (disease.contains("migraine")) {
                System.out.println("# Migraine: Rest in dark room.\n# Tablet: Triptans (doctor-prescribed).");
                System.out.println(" * Tip: Avoid loud sounds and strong smells.");
                System.out.println(" > Keep a migraine diary to identify triggers.");
                System.out.println(" > Maintain regular sleep and meal schedules.");
                System.out.println(" > Limit caffeine and alcohol.");
                System.out.println(" > Seek specialist if headaches are frequent/severe.");
            } else if (disease.contains("constipation")) {
                System.out.println("# Constipation: Eat fiber-rich food, drink water.\n# Tablet: Mild laxatives.");
                System.out.println(" * Tip: Eat papaya and banana.");
                System.out.println(" > Increase dietary fiber (fruits, vegetables, whole grains).");
                System.out.println(" > Drink at least 2 liters of water daily.");
                System.out.println(" > Exercise or walk daily to stimulate bowel movements.");
                System.out.println(" > Avoid prolonged use of strong laxatives without doctor advice.");
            } else if (disease.contains("acidity") || disease.contains("heartburn")) {
                System.out.println("# Acidity: Avoid spicy food.\n# Tablet: Antacids.");
                System.out.println(" * Tip: Drink cold milk.");
                System.out.println(" > Avoid late-night eating and lying down immediately after meals.");
                System.out.println(" > Reduce coffee, alcohol and fried foods.");
                System.out.println(" > Elevate head while sleeping if refluxive symptoms occur.");
                System.out.println(" > See doctor for recurrent severe symptoms.");
            } else if (disease.contains("tooth") || disease.contains("toothache") || disease.contains("dental")) {
                System.out.println("# Toothache: Rinse with warm salt water.\n# Tablet: Pain relievers.");
                System.out.println(" * Tip: Avoid sweets and cold foods.");
                System.out.println(" > Maintain oral hygiene and brush twice daily.");
                System.out.println(" > Use cold compress externally for swelling.");
                System.out.println(" > See a dentist promptly for cavities or abscess.");
                System.out.println(" > Avoid chewing on the painful side.");
            } else if (disease.contains("diarrhea")) {
                System.out.println("# Diarrhea: Drink ORS, stay hydrated.\n# Tablet: Oral rehydration salts.");
                System.out.println(" * Tip: Eat curd and avoid oily food.");
                System.out.println(" > Take small sips of ORS frequently.");
                System.out.println(" > Avoid dairy and oily/fried foods until recovery.");
                System.out.println(" > Eat bland foods (rice, banana, toast) as tolerated.");
                System.out.println(" > Seek medical help for high fever or blood in stool.");
            } else if (disease.contains("depression")) {
                System.out.println("# Depression: Talk to friends, exercise.\n# Tablet: Antidepressants (doctor-prescribed).");
                System.out.println(" * Tip: Avoid staying alone for long.");
                System.out.println(" > Maintain routine, sleep and eating schedule.");
                System.out.println(" > Engage in physical activity and social contact.");
                System.out.println(" > Avoid alcohol and recreational drugs.");
                System.out.println(" > Consult mental health professional for therapy.");
            } else if (disease.contains("burn")) {
                System.out.println("# Minor Burn: Cool the area with running water.\n# Tablet: Pain relievers if needed.");
                System.out.println(" * Tip: Do not apply toothpaste or turmeric.");
                System.out.println(" > Cover burn with sterile moist dressing after cooling.");
                System.out.println(" > Avoid popping blisters; seek care if large or infected.");
                System.out.println(" > Tetanus shot may be needed if wound is severe.");
                System.out.println(" > For chemical or electrical burns, seek immediate medical help.");
            } else if (disease.contains("vomit") || disease.contains("vomiting")) {
                System.out.println("# Vomiting: Drink ORS, avoid heavy food.\n# Tablet: Antiemetic (doctor-prescribed).");
                System.out.println(" * Tip: Eat small meals.");
                System.out.println(" > Sip clear fluids and avoid solid food until settled.");
                System.out.println(" > Try ginger or mint for nausea relief.");
                System.out.println(" > Avoid strong smells and oily foods.");
                System.out.println(" > See doctor for persistent vomiting or dehydration.");
            } else if (disease.contains("covid") || disease.contains("corona")) {
                System.out.println("# COVID: Rest, hydration.\n# Tablet: Paracetamol (for fever) and follow doctor guidance.");
                System.out.println(" * Tip: Isolate and monitor oxygen level.");
                System.out.println(" > Use pulse oximeter to monitor oxygen saturation.");
                System.out.println(" > Stay hydrated and rest; seek medical care if shortness of breath.");
                System.out.println(" > Follow public health guidance and testing protocols.");
                System.out.println(" > Keep medicine and follow-up plan from your physician.");
            } else if (disease.contains("wound") || disease.contains("injury")) {
                System.out.println("# Wound: Clean with antiseptic.\n# Tablet: Antibiotic ointment as advised.");
                System.out.println(" * Tip: Keep wound covered.");
                System.out.println(" > Clean and dress wound regularly to prevent infection.");
                System.out.println(" > Watch for signs of infection (redness, pus, fever).");
                System.out.println(" > Tetanus booster may be needed for certain injuries.");
                System.out.println(" > See doctor for deep, gaping, or heavily contaminated wounds.");
            } else if (disease.contains("gas") || disease.contains("gastric") || disease.contains("bloating")) {
                System.out.println("# Gas Problem: Avoid oily food.\n# Tablet: Antacids / Digestive enzyme.");
                System.out.println(" * Tip: Eat slowly and chew properly.");
                System.out.println(" > Avoid carbonated drinks and chewing gum.");
                System.out.println(" > Try carminative herbs (fennel, ajwain) after meals.");
                System.out.println(" > Avoid beans and heavy legumes if they trigger you.");
                System.out.println(" > Do light walking after meals to aid digestion.");
            } else if (disease.contains("ear") || disease.contains("ear pain")) {
                System.out.println("# Ear Pain: Warm compress.\n# Tablet: Ear drops (doctor-prescribed).");
                System.out.println(" * Tip: Do not use ear buds.");
                System.out.println(" > Avoid water entry into ear during showers/swimming.");
                System.out.println(" > See ENT for severe pain, discharge or hearing loss.");
                System.out.println(" > Keep head elevated to reduce pressure.");
                System.out.println(" > Avoid sudden altitude changes if symptomatic.");
            } else if (disease.contains("throat") || disease.contains("sore throat")) {
                System.out.println("# Sore Throat: Warm salt-water gargle.\n# Tablet: Lozenges / Paracetamol.");
                System.out.println(" * Tip: Avoid cold drinks.");
                System.out.println(" > Stay hydrated and inhale steam for relief.");
                System.out.println(" > Avoid irritants like smoke and spicy foods.");
                System.out.println(" > Rest voice and avoid shouting.");
                System.out.println(" > See doctor if difficulty breathing or high fever.");
            } else if (disease.contains("fatigue") || disease.contains("tired")) {
                System.out.println("# Fatigue: Proper sleep, nutrition.\n# Tablet: Multivitamins if needed.");
                System.out.println(" * Tip: Drink glucose water.");
                System.out.println(" > Evaluate sleep quality and aim for 7–8 hours.");
                System.out.println(" > Eat balanced meals with protein and complex carbs.");
                System.out.println(" > Avoid excessive caffeine late in day.");
                System.out.println(" > Check with doctor for underlying causes (thyroid, anemia).");
            } else if (disease.contains("anxiety")) {
                System.out.println("# Anxiety: Deep breathing, meditation.\n# Tablet: Only doctor-prescribed if needed.");
                System.out.println(" * Tip: Practice relaxation exercises.");
                System.out.println(" > Try grounding techniques when anxious.");
                System.out.println(" > Maintain routine and limit stimulants.");
                System.out.println(" > Consider therapy or counseling for persistent anxiety.");
                System.out.println(" > Exercise regularly to reduce symptoms.");
            } else if (disease.contains("cholesterol")) {
                System.out.println("# High Cholesterol: Avoid fried foods.\n# Tablet: Statins (doctor-prescribed).");
                System.out.println(" * Tip: Walk 20-30 minutes.");
                System.out.println(" > Increase soluble fiber (oats, pulses).");
                System.out.println(" > Avoid trans fats and processed snacks.");
                System.out.println(" > Include nuts and fatty fish in moderation.");
                System.out.println(" > Regular lipid profile tests as advised.");
            } else if (disease.contains("dizziness") || disease.contains("vertigo")) {
                System.out.println("# Dizziness: Drink water, avoid sudden movements.\n# Tablet: ORS or doctor-prescribed meds.");
                System.out.println(" * Tip: Sit or lie down immediately if dizzy.");
                System.out.println(" > Avoid sudden head turns and rise slowly from sitting.");
                System.out.println(" > Keep hydrated and check blood pressure.");
                System.out.println(" > If recurrent, see ENT or neurologist for evaluation.");
                System.out.println(" > Avoid driving when symptomatic.");
            } else if (disease.contains("period") || disease.contains("cramps") || disease.contains("menstrual")) {
                System.out.println("# Period Pain: Warm compress.\n# Tablet: Ibuprofen / Meftal Spas.");
                System.out.println(" * Tip: Drink warm water.");
                System.out.println(" > Gentle exercise and yoga can reduce cramps.");
                System.out.println(" > Avoid salty and caffeinated foods during menses.");
                System.out.println(" > Use heat pads for pain relief.");
                System.out.println(" > Consult gynecologist for very heavy or irregular bleeding.");
            } else if (disease.contains("sleep") || disease.contains("insomnia")) {
                System.out.println("# Sleep Problem: Avoid screens before bed.\n# Tablet: Melatonin (doctor-prescribed).");
                System.out.println(" * Tip: Maintain fixed sleep schedule.");
                System.out.println(" > Create a calming bedtime routine (no screens).");
                System.out.println(" > Avoid heavy meals and caffeine late in the day.");
                System.out.println(" > Keep bedroom dark and cool for better sleep.");
                System.out.println(" > Seek help if insomnia persists > 2–3 weeks.");
            } else if (disease.contains("dehydration")) {
                System.out.println("# Dehydration: Drink ORS, coconut water.\n# Tablet: ORS sachets.");
                System.out.println(" * Tip: Avoid sunlight.");
                System.out.println(" > Sip fluids frequently rather than gulping.");
                System.out.println(" > Include oral rehydration salts if diarrhoea/vomiting.");
                System.out.println(" > Rest in cool shaded area and avoid exertion.");
                System.out.println(" > Seek urgent care for dizziness or low urine output.");
            } else if (disease.contains("flu") || disease.contains("influenza")) {
                System.out.println("# Flu: Rest, warm fluids.\n# Tablet: Paracetamol and antiviral if prescribed.");
                System.out.println(" * Tip: Take steam inhalation.");
                System.out.println(" > Isolate to avoid transmission to others.");
                System.out.println(" > Keep hydrated and get adequate rest.");
                System.out.println(" > Seek doctor early in elderly, pregnant or comorbid patients.");
                System.out.println(" > Follow vaccination advice annually where available.");
            } else if (disease.contains("ulcer") || disease.contains("peptic") || disease.contains("gastric ulcer")) {
                System.out.println("# Ulcer: Avoid spicy food.\n# Tablet: Antacids / Omeprazole (doctor-prescribed).");
                System.out.println(" * Tip: Eat small, frequent meals.");
                System.out.println(" > Avoid NSAIDs and smoking which worsen ulcers.");
                System.out.println(" > Reduce caffeine and alcohol intake.");
                System.out.println(" > Follow doctor instructions for complete treatment course.");
                System.out.println(" > Seek care for severe abdominal pain or bleeding.");
            } else if (disease.contains("thyroid")) {
                System.out.println("# Thyroid: Take medicine at same time daily.\n# Tablet: Thyroxine (doctor-prescribed).");
                System.out.println(" * Tip: Avoid skipping doses.");
                System.out.println(" > Regularly monitor TSH/T3/T4 as advised.");
                System.out.println(" > Take medication on empty stomach for best absorption.");
                System.out.println(" > Avoid herbal/supplement interactions without consulting doctor.");
                System.out.println(" > Keep long-term follow-up with endocrinologist.");
            } else if (disease.contains("jaundice")) {
                System.out.println("# Jaundice: Drink plenty of water.\n# Tablet: Doctor-prescribed only.");
                System.out.println(" * Tip: Eat light, protein-rich foods.");
                System.out.println(" > Avoid alcohol and hepatotoxic medicines.");
                System.out.println(" > Monitor urine color and stool for abnormalities.");
                System.out.println(" > Seek prompt medical evaluation for jaundice.");
                System.out.println(" > Follow liver specialist's dietary and medication plan.");
            } else if (disease.contains("malaria")) {
                System.out.println("# Malaria: Rest, hydration.\n# Tablet: Antimalarial tablets (doctor-prescribed).");
                System.out.println(" * Tip: Use mosquito nets.");
                System.out.println(" > Seek prompt testing (blood smear / rapid test) if fever.");
                System.out.println(" > Take full course of antimalarial drugs as prescribed.");
                System.out.println(" > Use mosquito repellents and clear stagnant water.");
                System.out.println(" > Monitor for severe symptoms and seek urgent care.");
            } else if (disease.contains("typhoid")) {
                System.out.println("# Typhoid: Soft diet.\n# Tablet: Antibiotics (doctor-prescribed).");
                System.out.println(" * Tip: Avoid outside food.");
                System.out.println(" > Maintain strict hand hygiene and safe food practices.");
                System.out.println(" > Complete full antibiotic course as directed.");
                System.out.println(" > Rest and drink plenty of fluids.");
                System.out.println(" > Follow up with stool/ blood tests as advised.");
            } else if (disease.contains("kidney") || disease.contains("stone") || disease.contains("renal")) {
                System.out.println("# Kidney Stone: Drink lots of water.\n# Tablet: Pain relievers.");
                System.out.println(" * Tip: Drink coconut water.");
                System.out.println(" > Increase fluid intake to help pass stones.");
                System.out.println(" > Avoid high-oxalate foods if prone to stones.");
                System.out.println(" > Seek urologist advice for stones that don't pass.");
                System.out.println(" > Pain control and imaging may be necessary.");
            } else if (disease.contains("anemia") || disease.contains("hb") || disease.contains("iron")) {
                System.out.println("# Anemia: Eat leafy vegetables.\n# Tablet: Iron supplements.");
                System.out.println(" * Tip: Eat jaggery and dates.");
                System.out.println(" > Take iron with vitamin C for better absorption.");
                System.out.println(" > Avoid tea/coffee with iron-rich meals.");
                System.out.println(" > Get blood tests to confirm type of anemia.");
                System.out.println(" > Follow up with doctor for chronic or severe anemia.");
            } else if (disease.contains("sinus")) {
                System.out.println("# Sinus: Steam inhalation.\n# Tablet: Antihistamines / Decongestants.");
                System.out.println(" * Tip: Avoid cold places.");
                System.out.println(" > Use saline nasal spray to clear passages.");
                System.out.println(" > Avoid allergens and irritating fumes.");
                System.out.println(" > See ENT if recurrent infections or facial pain.");
                System.out.println(" > Keep hydrated and rest voice if sore throat present.");
            } else if (disease.contains("acne") || disease.contains("pimple")) {
                System.out.println("# Acne: Wash face regularly.\n# Tablet: Topical benzoyl peroxide / retinoid.");
                System.out.println(" * Tip: Avoid oily foods.");
                System.out.println(" > Use non-comedogenic skin products.");
                System.out.println(" > Avoid picking or squeezing pimples.");
                System.out.println(" > Maintain gentle cleansing twice daily.");
                System.out.println(" > See dermatologist for severe or cystic acne.");
            } else if (disease.contains("hairfall") || disease.contains("hair")) {
                System.out.println("# Hairfall: Healthy diet.\n# Tablet: Biotin or doctor-advised supplements.");
                System.out.println(" * Tip: Oil hair twice a week.");
                System.out.println(" > Avoid tight hairstyles and excessive heat styling.");
                System.out.println(" > Ensure adequate protein and iron intake.");
                System.out.println(" > Massage scalp to improve circulation.");
                System.out.println(" > Consult dermatologist if sudden or patchy hair loss.");
            } else if (disease.contains("uti") || disease.contains("urine") || disease.contains("urinary")) {
                System.out.println("# UTI: Drink plenty of water.\n# Tablet: Antibiotics (doctor-prescribed).");
                System.out.println(" * Tip: Drink cranberry juice.");
                System.out.println(" > Urinate frequently and wipe front to back (women).");
                System.out.println(" > Avoid holding urine for long periods.");
                System.out.println(" > Complete full antibiotic course.");
                System.out.println(" > See doctor for recurrent UTIs or fever.");
            } else if (disease.contains("food poison") || disease.contains("food poisoning") || disease.contains("poison")) {
                System.out.println("# Food Poisoning: ORS, rest.\n# Tablet: Antibiotics only if bacterial and prescribed.");
                System.out.println(" * Tip: Avoid outside food for 2 days.");
                System.out.println(" > Stay hydrated with ORS or clear fluids.");
                System.out.println(" > Avoid solid foods until vomiting settles.");
                System.out.println(" > Seek care for high fever, blood in stool, or dehydration.");
                System.out.println(" > Practice food hygiene to prevent recurrence.");
            } else if (disease.contains("itching") || disease.contains("pruritus")) {
                System.out.println("# Itching: Keep area clean.\n# Tablet: Antihistamines.");
                System.out.println(" * Tip: Avoid scratching.");
                System.out.println(" > Use cool compresses and fragrance-free moisturizers.");
                System.out.println(" > Avoid known irritants and hot showers.");
                System.out.println(" > See dermatologist for persistent or spreading itch.");
                System.out.println(" > Keep nails short to reduce skin damage.");
            } else if (disease.contains("low bp") || disease.contains("hypotension")) {
                System.out.println("# Low BP: Drink salty water if advised.\n# Tablet: ORS and follow doctor guidance.");
                System.out.println(" * Tip: Eat sweet or chocolate in acute episodes.");
                System.out.println(" > Rise slowly from sitting/lying positions.");
                System.out.println(" > Stay hydrated and include small frequent meals.");
                System.out.println(" > Wear compression stockings if recommended.");
                System.out.println(" > See doctor for recurrent fainting or severe symptoms.");
            } else if (disease.contains("sciatica")) {
                System.out.println("# Sciatica: Stretching and avoid long sitting.\n# Tablet: Pain relievers.");
                System.out.println(" * Tip: Avoid long sitting.");
                System.out.println(" > Do nerve-gliding and hamstring stretches gently.");
                System.out.println(" > Use lumbar support and avoid heavy lifting.");
                System.out.println(" > Apply heat/cold packs for symptom relief.");
                System.out.println(" > See physiotherapist for targeted program.");
            } else if (disease.contains("frustration") || disease.contains("stress")) {
                System.out.println("# Stress / Frustration: Deep breathing.\n# Tablet: Not recommended without doctor.");
                System.out.println(" * Tip: Practice meditation.");
                System.out.println(" > Take short breaks and practice time-management.");
                System.out.println(" > Talk to friends or counselor about feelings.");
                System.out.println(" > Engage in enjoyable physical activity.");
                System.out.println(" > Limit stimulants like caffeine when stressed.");
            } else if (disease.contains("neck pain")) {
                System.out.println("# Neck Pain: Gentle stretching.\n# Tablet: Pain relievers.");
                System.out.println(" * Tip: Correct posture while sitting.");
                System.out.println(" > Use ergonomic pillow and avoid excessive phone use.");
                System.out.println(" > Do chin tucks and neck range-of-motion exercises.");
                System.out.println(" > Apply warm compress for stiffness relief.");
                System.out.println(" > See physiotherapist for chronic problems.");
            } else if (disease.contains("leg pain")) {
                System.out.println("# Leg Pain: Massage, rest.\n# Tablet: Calcium / Pain relievers if needed.");
                System.out.println(" * Tip: Do light stretching.");
                System.out.println(" > Elevate leg for swelling and rest as needed.");
                System.out.println(" > Stay hydrated to avoid cramps.");
                System.out.println(" > Wear proper footwear and avoid sudden intense exercise.");
                System.out.println(" > See doctor for persistent or severe pain.");
            } else if (disease.contains("pneumonia")) {
                System.out.println("# Pneumonia: Rest, oxygen if needed.\n# Tablet: Antibiotics (doctor-prescribed).");
                System.out.println(" * Tip: Seek medical attention early.");
                System.out.println(" > Complete full antibiotic course as directed.");
                System.out.println(" > Stay hydrated and use breathing exercises.");
                System.out.println(" > Elderly and comorbid patients need close monitoring.");
                System.out.println(" > Get chest X-ray and follow-up with physician.");
            } else if (disease.contains("dengue")) {
                System.out.println("# Dengue: Rest, hydration and monitor platelets.\n# Tablet: Paracetamol only (avoid NSAIDs).");
                System.out.println(" * Tip: Use mosquito control measures.");
                System.out.println(" > Monitor platelet counts and hematocrit as advised.");
                System.out.println(" > Avoid aspirin/ibuprofen due to bleeding risk.");
                System.out.println(" > Seek urgent care for severe abdominal pain, bleeding, or persistent vomiting.");
                System.out.println(" > Use mosquito nets and repellents to prevent further spread.");
            } else if (disease.contains("bronchitis")) {
                System.out.println("# Bronchitis: Rest, steam and avoid smoking.\n# Tablet: Cough expectorant as prescribed.");
                System.out.println(" * Tip: Avoid dusty places.");
                System.out.println(" > Use humidifier and drink warm fluids.");
                System.out.println(" > Avoid smoking and second-hand smoke exposure.");
                System.out.println(" > Seek care for wheeze or difficulty breathing.");
                System.out.println(" > Vaccination for influenza may reduce risk.");
            } else if (disease.contains("hepatitis") || disease.contains("liver")) {
                System.out.println("# Hepatitis: Rest and liver-friendly diet.\n# Tablet: Doctor-prescribed only.");
                System.out.println(" * Tip: Avoid alcohol and fatty foods.");
                System.out.println(" > Ensure vaccinations where applicable (Hep A/B).");
                System.out.println(" > Avoid hepatotoxic drugs and supplements without advice.");
                System.out.println(" > Monitor liver function tests as instructed.");
                System.out.println(" > Follow up with hepatologist for chronic cases.");
            } else if (disease.contains("stroke") || disease.contains("cva")) {
                System.out.println("# Stroke: Emergency - seek immediate medical help.\n# Tablet: Emergency treatments only in hospital.");
                System.out.println(" * Tip: Check for FAST signs (Face, Arms, Speech, Time).");
                System.out.println(" > Call emergency services immediately if stroke suspected.");
                System.out.println(" > Do not give food or drinks until assessed.");
                System.out.println(" > Note time of symptom onset for treatment decisions.");
                System.out.println(" > Rapid hospital evaluation improves outcomes.");
            } else if (disease.contains("heart attack") || disease.contains("angina") || disease.contains("mi")) {
                System.out.println("# Heart Attack: Emergency - call for urgent help.\n# Tablet: Aspirin only if advised while awaiting care.");
                System.out.println(" * Tip: Do not ignore chest pain or breathlessness.");
                System.out.println(" > Chew aspirin immediately if advised and NOT contraindicated.");
                System.out.println(" > Keep patient calm and monitor breathing until help arrives.");
                System.out.println(" > Avoid driving; get emergency medical transport.");
                System.out.println(" > Early reperfusion treatment in hospital saves lives.");
            } else if (disease.contains("arrhythmia") || disease.contains("palpitation")) {
                System.out.println("# Arrhythmia / Palpitations: Check pulse and rest.\n# Tablet: Only doctor-prescribed antiarrhythmics.");
                System.out.println(" * Tip: Avoid stimulants like caffeine and nicotine.");
                System.out.println(" > Sit or lie down and breathe slowly to calm heart rate.");
                System.out.println(" > If dizzy or faint, seek emergency care.");
                System.out.println(" > Follow cardiologist for persistent or recurrent episodes.");
                System.out.println(" > Maintain electrolyte balance (hydration, salt as advised).");
            } else if (disease.contains("eczema") || disease.contains("psoriasis") || disease.contains("cellulitis")) {
                System.out.println("# Skin Condition: Keep area clean and moisturized.\n# Tablet: Topical steroids/antibiotics as prescribed.");
                System.out.println(" * Tip: Avoid harsh soaps and hot baths.");
                System.out.println(" > Use fragrance-free emollients regularly.");
                System.out.println(" > Avoid scratching to reduce infection risk.");
                System.out.println(" > See dermatologist for targeted treatment plans.");
                System.out.println(" > Follow prescribed courses for bacterial infections (cellulitis).");
            } else if (disease.contains("glaucoma") || disease.contains("cataract")) {
                System.out.println("# Eye Condition: See ophthalmologist for assessment.\n# Tablet: Eye drops or surgery as advised by specialist.");
                System.out.println(" * Tip: Regular eye checkups are important.");
                System.out.println(" > Avoid rubbing eyes and track vision changes.");
                System.out.println(" > Follow specialist's instructions for eye drops usage.");
                System.out.println(" > Early detection preserves vision; seek prompt exams.");
                System.out.println(" > Manage systemic conditions like diabetes that affect eyes.");
            } else if (disease.contains("pregnancy") || disease.contains("pregnant")) {
                System.out.println("# Pregnancy: Regular antenatal care.\n# Tablet: Folic acid and iron as prescribed.");
                System.out.println(" * Tip: Avoid alcohol and smoking.");
                System.out.println(" > Have balanced nutrition and prenatal vitamins.");
                System.out.println(" > Attend regular checkups and ultrasounds as scheduled.");
                System.out.println(" > Avoid medications without obstetrician approval.");
                System.out.println(" > Seek immediate care for bleeding or severe pain.");
            } else if (disease.contains("appendicitis") || disease.contains("appendix")) {
                System.out.println("# Appendicitis: Emergency—seek immediate surgical care.\n# Tablet: Do not take painkillers to mask pain without advice.");
                System.out.println(" * Tip: Avoid eating or drinking until assessed.");
                System.out.println(" > Look for severe localized right lower abdominal pain.");
                System.out.println(" > Do not self-medicate; urgent surgical opinion needed.");
                System.out.println(" > Emergency imaging and surgery often required.");
                System.out.println(" > Rapid care prevents complications like perforation.");
            } else if (disease.contains("sepsis")) {
                System.out.println("# Sepsis: Medical emergency—seek immediate hospital care.\n# Tablet: IV antibiotics and supportive care in hospital.");
                System.out.println(" * Tip: High fever, confusion or very low BP are warning signs.");
                System.out.println(" > Early recognition and rapid antibiotics are lifesaving.");
                System.out.println(" > Monitor vital signs closely and seek urgent help.");
                System.out.println(" > Follow hospital treatment and supportive measures.");
                System.out.println(" > Prevent infections by prompt wound care and hygiene.");
            } else if (disease.contains("bronchiectasis") || disease.contains("tb") || disease.contains("tuberculosis")) {
                System.out.println("# TB / Chronic Lung: Long-term antibiotic therapy.\n# Tablet: Anti-TB regimen as prescribed.");
                System.out.println(" * Tip: Complete full course of treatment.");
                System.out.println(" > Follow strict medication schedule and attend follow-ups.");
                System.out.println(" > Practice cough hygiene and use mask if infectious.");
                System.out.println(" > Seek pulmonary specialist care for chronic lung disease.");
                System.out.println(" > Monitor side effects of long-term medications.");
            } else if (disease.contains("chest pain") && !(disease.contains("heart attack"))) {
                System.out.println("# Chest Pain: Evaluate cause—seek medical assessment.\n# Tablet: Based on diagnosis (antacids, bronchodilators, etc.).");
                System.out.println(" * Tip: Do not ignore persistent chest pain.");
                System.out.println(" > Check for cardiac vs non-cardiac causes with doctor.");
                System.out.println(" > Avoid strenuous activity until cause known.");
                System.out.println(" > Seek emergency care if pain radiates or breathing is affected.");
                System.out.println(" > Follow medical tests (ECG, enzymes, X-ray) as advised.");
            } else {
                System.out.println("# Sorry, suggestions for '" + disease + "' are not available yet.");
                System.out.println(" > Try to contact a doctor for unusual symptoms.");
            }
        }
    }

    // ---------------------- Data file helpers ----------------------
    private static void ensureDataFile() {
        try {
            Path p = Paths.get(FILE_NAME);
            if (!Files.exists(p)) Files.createFile(p);
        } catch (IOException e) {
            System.out.println("Unable to create data file: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void loadUsersFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1); // allow empty fields
                if (parts.length < 5) continue;
                String phone = parts[0];
                String name = parts[1];
                int age = Integer.parseInt(parts[2]);
                String gender = parts[3];
                String passwordHash = parts[4];
                users.put(phone, new User(phone, name, age, gender, passwordHash));
            }
        } catch (FileNotFoundException ignored) {
        } catch (IOException e) {
            System.out.println("Error reading users file: " + e.getMessage());
        } catch (NumberFormatException ignored) {
            // skip malformed lines
        }
    }

    private static void appendUserToFile(User user) {
        String line = String.join(",", user.phone, user.name, String.valueOf(user.age), user.gender, user.passwordHash);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving user to file: " + e.getMessage());
        }
    }

    private static void rewriteAllUsersToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, false))) {
            for (User u : users.values()) {
                String line = String.join(",", u.phone, u.name, String.valueOf(u.age), u.gender, u.passwordHash);
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error rewriting users file: " + e.getMessage());
        }
    }

    // ---------------------- Utility helpers ----------------------
    private static String promptNonEmpty(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static String promptPassword(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    private static String hashSHA256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private static void printlnCentered(String s) {
        System.out.println(s);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    // ---------------------- Inner User class ----------------------
    private static class User {
        final String phone;
        final String name;
        final int age;
        final String gender;
        final String passwordHash;

        User(String phone, String name, int age, String gender, String passwordHash) {
            this.phone = phone;
            this.name = name;
            this.age = age;
            this.gender = gender;
            this.passwordHash = passwordHash;
        }
    }
}
