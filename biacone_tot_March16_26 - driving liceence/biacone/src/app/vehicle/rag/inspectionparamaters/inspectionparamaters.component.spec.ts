import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InspectionparamatersComponent } from './inspectionparamaters.component';

describe('InspectionparamatersComponent', () => {
  let component: InspectionparamatersComponent;
  let fixture: ComponentFixture<InspectionparamatersComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ InspectionparamatersComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InspectionparamatersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
