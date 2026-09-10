import DetailPdvPage from "../components/DetailPdvPage";
import { exercicePrecedent } from "../utils/detailPdvExercice";

function DetailPdvAMoins1() {
  return <DetailPdvPage config={exercicePrecedent()} />;
}

export default DetailPdvAMoins1;
