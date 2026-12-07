To get repository:

Authenticate with git if you need to by running:
"git credential-manager github login"

Create a folder where you want the repository to be in.
Run "git clone https://github.com/YellowCardinal/IT326_Project.git" in that folder.
Enter the project root folder

To run:

1. Make sure you have java 21 installed and configured as your JAVA_HOME and PATH environment variable

2. Download from: https://adoptium.net/temurin/releases
On windows 11 you can do this by:
Settings > System > About > Advanced System Settings(Under Device Info) > Environment Variables > Select Path under System Variables. > Click Edit >
Add in %java 21 install location%\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin > Move it to the top.
Edit your JAVA_HOME environment variable in the same way or click new, name it "JAVA_HOME" and add in the java 21 /bin file and move it to the top. 

3. Type ".\mvnw.cmd clean spring-boot:run" from project root folder in terminal.

4. Open a browser and type "http://localhost:8080" as the url

5. press ctrl c in terminal to stop hosting.

MongoDB connection:

- Put the connection URI in the project root `.env` file as `MONGODB_URI=...`.

To get new changes:
git pull origin main

To push changes:
git add .
git commit -m "commit message"
git push origin main

To make a branch:
git switch -c branch-name (This creates the branch)
git branch (This shows the current branches)
git switch branch-name (Switches to a branch)

For branches, use "git push origin branch-name" to push to your branch.
Don't use git push origin main

After you pushed your branch to github servers(origin), go onto github's website and open the repository
Click "Pull Requests"
Click green "New Pull Request" button.
Select it so it's "main <- branch-name" 
(You are merging your branch into main)
Click "Create Pull Request"
Click green "Merge Pull Request" button.
