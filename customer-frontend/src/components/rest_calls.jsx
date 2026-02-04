
async function getMenuItems(section,allergen){
  try{
    const response = await fetch("http://localhost:8080/menu-item"); // endpoint is there for example
    if (response.ok){
      const data = await response.json();
      console.log(data);
    }else{
      throw new Error('Failed to fetch menu items');
    }
  } catch (error) {
    console.error('Error', error);
  }
}

export default getMenuItems;