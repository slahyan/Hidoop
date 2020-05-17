echo "supression des données.."
rm -r "/tmp/Hidoop"
rm "/work/data.txt"
rm "/work/sourceMonteCarlo.txt"
echo "données supprimées !"
echo "nettoyage des machines..." 
ssh diabolo "pkill java" &
sleep 5
ssh boole "pkill java ; rm -r /tmp/Hidoop" &
sleep 5
ssh yoda "pkill java ; rm -r /tmp/Hidoop" &
sleep 5
echo "nettoyage des machines terminé !"




