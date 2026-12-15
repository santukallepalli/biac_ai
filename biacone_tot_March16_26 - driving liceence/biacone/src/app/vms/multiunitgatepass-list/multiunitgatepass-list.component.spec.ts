import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MultiunitgatepassListComponent } from './multiunitgatepass-list.component';

describe('MultiunitgatepassListComponent', () => {
  let component: MultiunitgatepassListComponent;
  let fixture: ComponentFixture<MultiunitgatepassListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MultiunitgatepassListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MultiunitgatepassListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
