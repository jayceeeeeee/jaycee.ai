// Get the container element
const container_ensemble = document.getElementById('ensemble-container');
const margin_elements_ensemble = 4;
const height_elements_ensemble = getTextHeight('x');

function display_ensemble(ensemble_to_display) {
	var elements_ensemble = ensemble_to_display['elements'];
	container_ensemble.innerHTML = '';
	// Calculate the total width of all elements including spacing
	const totalWidth = (elements_ensemble.length * margin_elements_ensemble) + elements_ensemble.reduce((acc, item) => acc + getTextWidth(item['txt']), 0);

	// Calculate the starting left position for the elements to be centered
	const startPosition = Math.max(0, (container_ensemble.offsetWidth - totalWidth) / 2);

	// Create and position each element
	let leftPosition = startPosition;
	elements_ensemble.forEach((item, index) => {
		// Create a new element
		const element = document.createElement('div');

		element.className = "block_ensemble block_ensemble_horizontal";
		element.setAttribute('list', item['list']);

		element.style.left = leftPosition + 'px';
		element.textContent = item['txt'];

		// Add the element to the container
		container_ensemble.appendChild(element);
		
		place_list_element(element, item['list_pointed_elements'], item['cross_element']);

		// Update the left position for the next element
		leftPosition += margin_elements_ensemble + getTextWidth(item['txt']);
	});

	const element = document.createElement('span');
	element.className = "id_ensemble";
	element.textContent = ensemble_to_display['id'];
	// Add the element to the container
	container_ensemble.appendChild(element);
}

// Function to calculate the width of a text element
function getTextWidth(text) {
	const dummyElement = document.createElement('div');
	dummyElement.className = "block_ensemble block_ensemble_horizontal";
	dummyElement.textContent = text;
	container_ensemble.appendChild(dummyElement);
	const width = dummyElement.offsetWidth;
	container_ensemble.removeChild(dummyElement);
	return width;
}

// Function to calculate the width of a text element
function getTextHeight(text) {
	const dummyElement = document.createElement('div');
	dummyElement.className = "block_ensemble";
	dummyElement.textContent = text;
	container_ensemble.appendChild(dummyElement);
	const height = dummyElement.offsetHeight;
	container_ensemble.removeChild(dummyElement);
	return height;
}

function place_list_element(element, list, cross_indice) {
	// Create and position each element
	const elementRect = element.getBoundingClientRect();
	const containerRect = container_ensemble.getBoundingClientRect();

	const startPosition = {
	  top: elementRect.top - containerRect.top,
	  left: elementRect.left - containerRect.left,
	};
	
	list.forEach((item, index) => {
		if(index != cross_indice) {
			// Create a new element
			const new_element = document.createElement('div');

			new_element.className = "block_ensemble block_ensemble_vertical";

			new_element.style.top = (startPosition.top + ((index-cross_indice) * (height_elements_ensemble + margin_elements_ensemble))) + 'px';
			new_element.style.left = startPosition.left + 'px';
			new_element.style.width = element.offsetWidth + 'px';
			new_element.textContent = item;

			// Add the element to the container
			container_ensemble.appendChild(new_element);
		}
	});
}

/**/

function getEnsemble(id) {
	fetch('/api/db/ensemble?id='+id)
	.then(response => response.json())
	.then(data => {
		display_ensemble(data);
		display_cls(data['ccs']);
	});
}